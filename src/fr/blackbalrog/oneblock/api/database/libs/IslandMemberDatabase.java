package fr.blackbalrog.oneblock.api.database.libs;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.database.builder.ADatabase;
import fr.blackbalrog.oneblock.api.database.builder.DatabaseBuilder;
import fr.blackbalrog.oneblock.api.database.connection.Database;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;

public class IslandMemberDatabase extends ADatabase
{
	
	private Connection connection = OneBlock.getInstance().getDatabase().getConnection();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private Console console = OneBlock.getInstance().getConsole();
	private Database database = OneBlock.getInstance().getDatabase();
	
	public void createTableMember()
	{
		
		new DatabaseBuilder("island_members")
				
				.addStatement("CREATE TABLE IF NOT EXISTS {table} (island_id CHAR(36) PRIMARY KEY)")
				.addStatement("ALTER TABLE {table} ADD COLUMN member_uuid   CHAR(36)                NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN role          ENUM('OWNER','MEMBER')  NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN permissions   JSON                    NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN added_at      TIMESTAMP DEFAULT       CURRENT_TIMESTAMP")
				
				.addStatement("PRIMARY KEY(island_id, member_uuid)")
				.addStatement("FOREIGN KEY(island_id) REFERENCES islands(island_id) ON DELETE CASCADE")
				.addStatement("INDEX idx_member(member_uuid)")
				.build();
		
		/*
		String sql = """
            CREATE TABLE IF NOT EXISTS island_members (
              island_id     CHAR(36)               NOT NULL,
              member_uuid   CHAR(36)               NOT NULL,
              role          ENUM('OWNER','MEMBER') NOT NULL,
              permissions   JSON                   NOT NULL,
              added_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
              PRIMARY KEY(island_id, member_uuid),
              FOREIGN KEY(island_id) REFERENCES islands(island_id) ON DELETE CASCADE,
              INDEX idx_member(member_uuid)
            );
            """;
		
		try (Statement statement = this.connection.createStatement())
		{
			statement.executeUpdate(sql);
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur création table island_members: " + exeption.getMessage());
			//exeption.printStackTrace();
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
		}
		*/
	}
	
	/**
	 * Insert ou met à jour un lien joueur↔île avec son rôle et ses permissions.
	 */
	public void upsertMember(UUID islandId, SessionIslandMember sessionIslandMember, UUID member)
	{
		String sql = """
        REPLACE INTO island_members (
            island_id, member_uuid, role, permissions
        ) VALUES (?, ?, ?, ?);
    """;
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			preparedStatement.setString(2, member.toString());
			preparedStatement.setString(3, sessionIslandMember.getRole(member).name());
			
			// Sérialiser les permissions du membre en JSON
			Map<Permissions, Boolean> memberPermissions = sessionIslandMember.getPermissionMemberMap().get(member);
			JSONObject permissionsJSON = new JSONObject();
			
			if (memberPermissions != null)
			{
				for (Map.Entry<Permissions, Boolean> entry : memberPermissions.entrySet())
				{
					permissionsJSON.put(entry.getKey().name(), entry.getValue());
				}
			}
			else
			{
				this.console.setDebug("Aucune permission trouvée pour le membre " + member);
			}
			
			preparedStatement.setString(4, permissionsJSON.toString());
			preparedStatement.executeUpdate();
		}
		catch (SQLException exception)
		{
			this.console.setError("Erreur upsertMember: " + exception.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
		}
	}
	
	
	/**
	 * @apiNote Sauvegarde les données du fichier dans la table
	 */
	public void sendFromFileToDatabase(String islandId)
	{
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Island_Members");
		Path filePath = dataFolderPath.resolve(islandId + ".sql");
		
		try
		{
			// Vérifier si le fichier existe
			if (Files.exists(filePath))
			{
				// Lire le contenu du fichier
				List<String> queries = Files.readAllLines(filePath, StandardCharsets.UTF_8);
				
				// Se connecter à la base de données
				try (Connection connection = this.database.getConnection())
				{
					// Exécuter chaque requête SQL lue du fichier
					for (String query : queries)
					{
						try (PreparedStatement preparedStatement = connection.prepareStatement(query))
						{
							// Exécuter la requête
							preparedStatement.executeUpdate();
						}
					}
					
					this.console.setDebug("Requête(s) SQL envoyée(s) à la base de données");
				}
			}
			else
			{
				this.console.setError("Le fichier SQL pour l'île " + islandId + " n'existe pas");
			}
		} catch (IOException | SQLException exception)
		{
			exception.printStackTrace();
		}
	}
	
	
	/**
	 * Charge ou crée une SessionIslandMember pour un joueur sur une île.
	 */
	public SessionIslandMember loadMember(UUID memberUuid, SessionIsland sessionIsland)
	{
		String sql = """
        SELECT role, permissions
        FROM island_members
        WHERE island_id = ?
        AND member_uuid = ?;
    """;
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, sessionIsland.getIslandId().toString());
			preparedStatement.setString(2, memberUuid.toString());
			
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
				
				if (!resultSet.next())
				{
					// Aucun membre trouvé, on retourne un membre vide
					return sessionIslandMember;
				}
				
				// Ajouter le membre et définir son rôle
				sessionIslandMember.addMember(memberUuid);
				sessionIslandMember.setRole(memberUuid, Role.valueOf(resultSet.getString("role")));
				
				// Désérialisation des permissions à partir du JSON
				String permissionsJson = resultSet.getString("permissions");
				if (permissionsJson != null && !permissionsJson.isEmpty())
				{
					JSONObject permissionsJSON = new JSONObject(permissionsJson);
					Map<Permissions, Boolean> memberPermissions = new HashMap<>();
					
					// Désérialisation des permissions
					for (String key : permissionsJSON.keySet())
					{
						try
						{
							Permissions permission = Permissions.valueOf(key); // Récupérer la permission à partir de son nom
							memberPermissions.put(permission, permissionsJSON.getBoolean(key)); // Ajouter la permission à la map
						}
						catch (IllegalArgumentException e)
						{
							this.console.setError("Permission invalide trouvée dans le JSON: " + key);
							continue;  // Ignorer les permissions invalides
						}
					}
					
					// Appliquer les permissions au membre
					sessionIslandMember.getPermissionMemberMap().put(memberUuid, memberPermissions);
				}
				else
				{
					this.console.setDebug("Aucune permission trouvée pour le membre " + memberUuid);
				}
				
				return sessionIslandMember;
			}
		}
		catch (SQLException exception)
		{
			this.console.setError("Erreur lors du chargement du membre de l'île: " + exception.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			return null;
		}
	}
	
	/**
	 * Pour une île, renvoie la liste des membres (UUID) peu importe le rôle.
	 */
	public List<UUID> getMembersForIsland(UUID islandId)
	{
		List<UUID> list = new ArrayList<>();
		String sql = """
            SELECT member_uuid
              FROM island_members
             WHERE island_id = ?;
            """;
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				while (resultSet.next())
				{
					list.add(UUID.fromString(resultSet.getString("member_uuid")));
				}
			}
		}
		catch (SQLException exeption)
		{
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//throw new RuntimeException(exeption);
		}
		return list;
	}
	
	/**
	 * A utiliser que si ont delete l'île
	 * @param islandId
	 */
	public void deleteMembersOfIsland(UUID islandId)
	{
		String sql = "DELETE FROM island_members WHERE island_id = ?;";
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			preparedStatement.executeUpdate();
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur deleteMembersOfIsland: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
		}
	}
	
	/**
	 *
	 * Supprime le joueur de l'île
	 *
	 * @param islandId
	 * @param memberUuid
	 */
	public void deleteMember(UUID islandId, UUID memberUuid)
	{
		String sql = "DELETE FROM island_members WHERE island_id = ? AND member_uuid = ?;";
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			preparedStatement.setString(2, memberUuid.toString());
			preparedStatement.executeUpdate();
		}
		catch (SQLException exeption)
		{
			console.setError("Erreur deleteMember: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//ex.printStackTrace();
		}
	}
	
}
