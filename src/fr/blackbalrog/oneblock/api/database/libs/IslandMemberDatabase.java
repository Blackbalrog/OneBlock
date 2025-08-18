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
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;

public class IslandMemberDatabase extends ADatabase
{
	
	public void createTableMember()
	{
		
		new DatabaseBuilder("island_members")
				
				.addStatement("CREATE TABLE IF NOT EXISTS {table} (island_id CHAR(36) PRIMARY KEY)")
				.addStatement("ALTER TABLE {table} ADD COLUMN member_uuid   CHAR(36)                NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN role          ENUM('OWNER','MEMBER')  NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN permissions   JSON                    NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN added_at      TIMESTAMP DEFAULT       CURRENT_TIMESTAMP")
				
				.addStatement("ALTER TABLE {table} ADD CONSTRAINT fk_islands FOREIGN KEY(island_id) REFERENCES islands(island_id) ON DELETE CASCADE")
				.addStatement("ALTER TABLE {table} ADD INDEX idx_member (member_uuid)")
				.build();
	}
	
	/**
	 * Insert ou met à jour un lien joueur↔île avec son rôle et ses permissions.
	 */
	public void upsertMember(UUID islandId, SessionIslandMember sessionIslandMember, UUID member)
	{
		final String sql = """
	        REPLACE INTO island_members (island_id, member_uuid, role, permissions)
	        VALUES (?, ?, ?, ?);
        """;
		
		try
		{
			super.withConnectionRetry(connection -> {
				try (PreparedStatement preparedStatement = connection.prepareStatement(sql))
				{
					preparedStatement.setString(1, islandId.toString());
					preparedStatement.setString(2, member.toString());
					preparedStatement.setString(3, sessionIslandMember.getRole(member).name());
					
					Map<Permissions, Boolean> memberPermissions = sessionIslandMember.getPermissionMemberMap().get(member);
					
					JSONObject permissionsJSON = new org.json.JSONObject();
					if (memberPermissions != null)
					{
						for (var entry : memberPermissions.entrySet())
						{
							permissionsJSON.put(entry.getKey().name(), entry.getValue());
						}
					}
					else
					{
						super.getConsole().setDebug("Aucune permission trouvée pour le membre " + member);
					}
					
					preparedStatement.setString(4, permissionsJSON.toString());
					preparedStatement.executeUpdate();
					return null;
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur upsertMember: " + exeption.getMessage());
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
			if (!Files.exists(filePath))
			{
				super.getConsole().setError("Le fichier SQL pour l'île " + islandId + " n'existe pas");
				return;
			}
			
			// Lire + filtrer
			List<String> queries = Files.readAllLines(filePath, StandardCharsets.UTF_8).stream()
					.map(String::trim)
					.filter(filter -> !filter.isEmpty() && !filter.startsWith("--") && !filter.startsWith("#"))
					.toList();
			
			if (queries.isEmpty())
			{
				super.getConsole().setDebug("Aucune requête à exécuter pour l'île " + islandId);
				return;
			}
			
			// Exécuter en transaction + batch, avec 1 retry réseau
			super.withConnectionRetry(connection -> {
				boolean oldAuto = connection.getAutoCommit();
				connection.setAutoCommit(false);
				try (Statement statement = connection.createStatement())
				{
					for (String querie : queries)
					{
						statement.addBatch(querie);
					}
					statement.executeBatch();
					connection.commit();
					super.getConsole().setDebug("Requête(s) SQL appliquée(s) pour l'île " + islandId);
				}
				catch (SQLException exeption)
				{
					try
					{
						connection.rollback();
					}
					catch (SQLException ignore) {}
					throw exeption;
				}
				finally
				{
					try
					{
						connection.setAutoCommit(oldAuto);
					}
					catch (SQLException ignore) {}
				}
				return null;
			});
			
		}
		catch (IOException exeption)
		{
			exeption.printStackTrace();
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("sendFromFileToDatabase(members, " + islandId + "): " + exeption.getMessage());
		}
	}

	
	
	/**
	 * Charge ou crée une SessionIslandMember pour un joueur sur une île.
	 */
	public SessionIslandMember loadMember(UUID memberUuid, SessionIsland sessionIsland)
	{
		final String sql = """
            SELECT role, permissions
            FROM island_members
            WHERE island_id = ?
                AND member_uuid = ?;
        """;
		
		try
		{
			return super.withConnectionRetry(conn -> {
				try (PreparedStatement preparedStatement = conn.prepareStatement(sql))
				{
					preparedStatement.setString(1, sessionIsland.getIslandId().toString());
					preparedStatement.setString(2, memberUuid.toString());
					
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
						
						if (!resultSet.next())
						{
							// Pas d'entrée en DB → on renvoie l'objet existant tel quel
							return sessionIslandMember;
						}
						
						// Rôle
						sessionIslandMember.addMember(memberUuid);
						sessionIslandMember.setRole(memberUuid, Role.valueOf(resultSet.getString("role")));
						
						// Permissions (JSON → Map<Permissions, Boolean>)
						String permissionsJson = resultSet.getString("permissions");
						if (permissionsJson != null && !permissionsJson.isEmpty())
						{
							JSONObject obj = new JSONObject(permissionsJson);
							Map<Permissions, Boolean> map = new java.util.EnumMap<>(Permissions.class);
							
							for (String key : obj.keySet())
							{
								try
								{
									Permissions perm = Permissions.valueOf(key);
									map.put(perm, obj.getBoolean(key));
								}
								catch (IllegalArgumentException ex)
								{
									super.getConsole().setError("Permission invalide dans le JSON: " + key);
								}
							}
							sessionIslandMember.getPermissionMemberMap().put(memberUuid, map);
						}
						else
						{
							super.getConsole().setDebug("Aucune permission trouvée pour le membre " + memberUuid);
						}
						return sessionIslandMember;
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur loadMember: " + exeption.getMessage());
			return null;
		}
	}
	
	
	/**
	 * Pour une île, renvoie la liste des membres (UUID) peu importe le rôle.
	 */
	public List<UUID> getMembersForIsland(UUID islandId)
	{
		String sql = "SELECT member_uuid FROM island_members WHERE island_id = ?;";
		List<UUID> list = new ArrayList<>();
		try (Connection connection = super.getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet rs = preparedStatement.executeQuery())
			{
				while (rs.next()) list.add(UUID.fromString(rs.getString(1)));
			}
			return list;
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("getMembersForIsland: " + exeption.getMessage());
			return list;
		}
	}

	
	/**
	 * A utiliser que si ont delete l'île
	 * @param islandId
	 */
	public void deleteMembersOfIsland(UUID islandId)
	{
		final String sql = "DELETE FROM island_members WHERE island_id = ?;";
		try
		{
			super.withConnectionRetry(conn -> {
				try (PreparedStatement preparedStatement = conn.prepareStatement(sql))
				{
					preparedStatement.setString(1, islandId.toString());
					preparedStatement.executeUpdate();
					return null;
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur deleteMembersOfIsland: " + exeption.getMessage());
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
		final String sql = "DELETE FROM island_members WHERE island_id = ? AND member_uuid = ?;";
		try
		{
			super.withConnectionRetry(conn -> {
				try (PreparedStatement preparedStatement = conn.prepareStatement(sql))
				{
					preparedStatement.setString(1, islandId.toString());
					preparedStatement.setString(2, memberUuid.toString());
					preparedStatement.executeUpdate();
					return null;
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur deleteMember: " + exeption.getMessage());
		}
	}
	
	
	// Renvoie l'île du joueur, ou null s'il n'est membre nulle part
	public UUID findIslandIdByMember(UUID memberUuid)
	{
		final String sql = "SELECT island_id FROM island_members WHERE member_uuid = ? LIMIT 1;";
		try
		{
			return super.withConnectionRetry(connexion -> {
				try (PreparedStatement preparedStatement = connexion.prepareStatement(sql))
				{
					preparedStatement.setString(1, memberUuid.toString());
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						return resultSet.next() ? UUID.fromString(resultSet.getString(1)) : null;
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("findIslandIdByMember: " + exeption.getMessage());
			return null;
		}
	}
	
}
