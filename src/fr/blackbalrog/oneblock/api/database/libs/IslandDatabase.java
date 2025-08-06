package fr.blackbalrog.oneblock.api.database.libs;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.builder.ADatabase;
import fr.blackbalrog.oneblock.api.database.builder.DatabaseBuilder;
import fr.blackbalrog.oneblock.api.database.connection.Database;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;

public class IslandDatabase extends ADatabase
{
	
	private Connection connection = OneBlock.getInstance().getDatabase().getConnection();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private Console console = OneBlock.getInstance().getConsole();
	private DefaultConfiguration configuration = OneBlock.getInstance().getConfiguration();
	private Database database = OneBlock.getInstance().getDatabase();
	private DefaultConfiguration configurationPrestiges = OneBlock.getInstance().getIslandPrestiges();
	
	public void createTable()
	{
		
		new DatabaseBuilder("islands")
				.addStatement("CREATE TABLE IF NOT EXISTS {table} (island_id CHAR(36) PRIMARY KEY)")
				
				.addStatement("ALTER TABLE {table} ADD COLUMN owner_uuid            CHAR(36)    NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN island_name           VARCHAR(36) NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN level                 INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN break_block           INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN prestiges             INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN center_location       INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN home_location         INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN regen_location        TEXT        NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN created_at TIMESTAMP  DEFAULT     CURRENT_TIMESTAMP")
				
				.addStatement("UNIQUE KEY (owner_uuid)")
				.build();
		
		
		/*
		String sql = """
			CREATE TABLE IF NOT EXISTS islands (
			  island_id        CHAR(36)      PRIMARY KEY,
			  owner_uuid       CHAR(36)      NOT NULL,
			  island_name      VARCHAR(255)  NOT NULL,
			  level            INT           NOT NULL,
			  break_block      INT           NOT NULL,
			  prestiges        INT           NOT NULL,
			  center_location  TEXT          NOT NULL,
			  home_location    TEXT          NOT NULL,
			  regen_location   TEXT          NOT NULL,
			  created_at       TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
			  UNIQUE KEY (owner_uuid)
			);
		""";
		try (Statement statement = this.connection.createStatement())
		{
			statement.executeUpdate(sql);
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur création table islands: " + exeption.getMessage());
			if (this.database.isDisconnected()) this.database.connect();
		}
		*/
	}
	
	public SessionIsland loadIsland(UUID islandId)
	{
		String sql = """
        SELECT owner_uuid,
               island_name,
               level,
               break_block,
               prestiges,
               center_location,
               home_location,
               regen_location
        FROM islands
        WHERE island_id = ?;
    """;
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				// Récupérer ou créer la session de l'île
				SessionIsland sessionIsland = this.sessionManager.getSessionIslandId(islandId);
				
				if (sessionIsland == null)
				{
					this.sessionManager.createSessionIslandId(islandId);
					sessionIsland = this.sessionManager.getSessionIslandId(islandId);
					sessionIsland.setIslandId(islandId);
				}
				
				if (!resultSet.next())
					return sessionIsland; // Si l'île n'existe pas, retourne la session vide
				
				// Initialisation des propriétés de l'île
				sessionIsland.setIslandId(islandId);
				sessionIsland.setOwner(UUID.fromString(resultSet.getString("owner_uuid")));
				sessionIsland.setIslandName(resultSet.getString("island_name"));
				sessionIsland.setLevel(resultSet.getInt("level"));
				sessionIsland.setCountBreakBlockGenerator(resultSet.getInt("break_block"));
				sessionIsland.setPrestige(resultSet.getInt("prestiges"));
				
				// Définir la taille de l'île en fonction du prestige
				int size = sessionIsland.getPrestige() == 0
						? this.configuration.getInt("Island.default.size")
						: this.configurationPrestiges.getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
				
				sessionIsland.setIslandSize(size / 2);
				
				JSONObject json;
				
				// Charger la location du centre
				json = new JSONObject(resultSet.getString("center_location"));
				sessionIsland.setCenterLocation(
						Bukkit.getWorld(json.getString("world")),
						json.getDouble("x"),
						json.getDouble("y"),
						json.getDouble("z"),
						(float) json.getDouble("yaw"),
						(float) json.getDouble("pitch")
				);
				
				// Charger la location de la maison
				json = new JSONObject(resultSet.getString("home_location"));
				sessionIsland.setHomeLocation(new Location(
						Bukkit.getWorld(json.getString("world")),
						json.getDouble("x"),
						json.getDouble("y"),
						json.getDouble("z"),
						(float) json.getDouble("yaw"),
						(float) json.getDouble("pitch")
				));
				
				// Charger la location du bloc de régénération
				json = new JSONObject(resultSet.getString("regen_location"));
				sessionIsland.setLocationBlockRegen(new Location(
						Bukkit.getWorld(json.getString("world")),
						json.getInt("x"),
						json.getInt("y"),
						json.getInt("z")
				));
				
				return sessionIsland;
			}
		}
		catch (SQLException exception)
		{
			this.console.setError("Erreur loadIsland: " + exception.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			return null;
		}
	}
	
	
	public void upsertIsland(SessionIsland sessionIsland)
	{
		String sql = """
			INSERT INTO islands (
			  island_id,
			  owner_uuid,
			  island_name,
			  level,
			  break_block,
			  prestiges,
			  center_location,
			  home_location,
			  regen_location
			) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
			ON DUPLICATE KEY UPDATE
			  owner_uuid       = VALUES(owner_uuid),
			  island_name      = VALUES(island_name),
			  level            = VALUES(level),
			  break_block      = VALUES(break_block),
			  prestiges        = VALUES(prestiges),
			  center_location  = VALUES(center_location),
			  home_location    = VALUES(home_location),
			  regen_location   = VALUES(regen_location);
		""";
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, sessionIsland.getIslandId().toString());
			preparedStatement.setString(2, sessionIsland.getOwnerUuid().toString());
			preparedStatement.setString(3, sessionIsland.getIslandName());
			preparedStatement.setInt(4, sessionIsland.getLevel());
			preparedStatement.setInt(5, sessionIsland.getCountBreakBlockGenerator());
			preparedStatement.setInt(6, sessionIsland.getPrestige());
			
			JSONObject json;
			
			json = new JSONObject()
					.put("world", sessionIsland.getCenterLocation().getWorld().getName())
					.put("x", sessionIsland.getCenterLocation().getX())
					.put("y", sessionIsland.getCenterLocation().getY())
					.put("z", sessionIsland.getCenterLocation().getZ())
					.put("yaw", sessionIsland.getCenterLocation().getYaw())
					.put("pitch", sessionIsland.getCenterLocation().getPitch());
			preparedStatement.setString(7, json.toString());
			
			json = new JSONObject()
					.put("world", sessionIsland.getHomeLocation().getWorld().getName())
					.put("x", sessionIsland.getHomeLocation().getX())
					.put("y", sessionIsland.getHomeLocation().getY())
					.put("z", sessionIsland.getHomeLocation().getZ())
					.put("yaw", sessionIsland.getHomeLocation().getYaw())
					.put("pitch", sessionIsland.getHomeLocation().getPitch());
			preparedStatement.setString(8, json.toString());
			
			json = new JSONObject()
					.put("world", sessionIsland.getLocationBlockRegen().getWorld().getName())
					.put("x", sessionIsland.getLocationBlockRegen().getX())
					.put("y", sessionIsland.getLocationBlockRegen().getY())
					.put("z", sessionIsland.getLocationBlockRegen().getZ());
			preparedStatement.setString(9, json.toString());
			
			preparedStatement.executeUpdate();
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur upsertIsland: " + exeption.getMessage());
			if (this.database.isDisconnected()) this.database.connect();
		}
	}
	
	/**
	 * @apiNote Sauvegarde les données du fichier dans la table
	 */
	public void sendFromFileToDatabase(String islandId)
	{
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Islands");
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
	 * Supprime une île (cascades sur island_members)
	 */
	public void deleteIsland(UUID islandId)
	{
		String sql = "DELETE FROM islands WHERE island_id = ?;";
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			preparedStatement.executeUpdate();
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur deleteIsland: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
		}
	}
	
	/**
	 * Retourne tous les UUID des îles existantes
	 */
	public List<UUID> getAllIslandIds()
	{
		List<UUID> list = new ArrayList<>();
		String sql = "SELECT island_id FROM islands;";
		
		try (Connection connection = this.database.getConnection();
		     Statement statement = connection.createStatement();
		     ResultSet resultSet = statement.executeQuery(sql)) {
			
			while (resultSet.next())
			{
				list.add(UUID.fromString(resultSet.getString(1)));
			}
			
			if (list.isEmpty())
			{
				this.console.setDebug("Aucune île trouvée dans la base de données");
			}
		}
		catch (SQLException exception)
		{
			this.console.setError("Erreur getAllIslandIds: " + exception.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			exception.printStackTrace();
		}
		return list;
	}
	
	
	/**
	 * Renvoie l'UUID du propriétaire d'une île
	 */
	public UUID getOwner(UUID islandId)
	{
		String sql = "SELECT owner_uuid FROM islands WHERE island_id = ?;";
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				return resultSet.next()
						? UUID.fromString(resultSet.getString("owner_uuid"))
						: null;
			}
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur getOwner: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
			return null;
		}
	}
	
	// Retourne le level de l'île, ou -1 si introuvable
	public int getLevel(UUID islandId)
	{
		String sql = "SELECT level FROM islands WHERE island_id = ?;";
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				return resultSet.next() ? resultSet.getInt("level") : -1;
			}
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur getLevel: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
			return -1;
		}
	}
	
	// Retourne la Location du center, ou null si introuvable
	public Location getCenterLocation(UUID islandId)
	{
		String sql = "SELECT center_location FROM islands WHERE island_id = ?;";
		
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				if (!resultSet.next()) return null;
				JSONObject centerLocationJSON = new JSONObject(resultSet.getString("center_location"));
				World worldLocationCenter = Bukkit.getWorld(centerLocationJSON.getString("world"));
				return new Location(
						worldLocationCenter,
						centerLocationJSON.getDouble("x"),
						centerLocationJSON.getDouble("y"),
						centerLocationJSON.getDouble("z"),
						(float) centerLocationJSON.getDouble("yaw"),
						(float) centerLocationJSON.getDouble("pitch")
				);
			}
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur getCenterLocation: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
			return null;
		}
	}
	
	// Retourne la Location du home, ou null si introuvable
	public Location getHomeLocation(UUID islandId)
	{
		String sql = "SELECT home_location FROM islands WHERE island_id = ?;";
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				if (!resultSet.next()) return null;
				JSONObject homeLocationJSON = new JSONObject(resultSet.getString("home_location"));
				World worldLocationHome = Bukkit.getWorld(homeLocationJSON.getString("world"));
				return new Location(
						worldLocationHome,
						homeLocationJSON.getDouble("x"),
						homeLocationJSON.getDouble("y"),
						homeLocationJSON.getDouble("z"),
						(float) homeLocationJSON.getDouble("yaw"),
						(float) homeLocationJSON.getDouble("pitch")
				);
			}
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur getHomeLocation: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
			return null;
		}
	}
	
	// Retourne la Location du bloc de régénération, ou null si introuvable
	public Location getRegenLocation(UUID islandId)
	{
		String sql = "SELECT regen_location FROM islands WHERE island_id = ?;";
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				if (!resultSet.next()) return null;
				JSONObject regenBlockLocationJSON = new JSONObject(resultSet.getString("regen_location"));
				World worldLocationRegenBlock = Bukkit.getWorld(regenBlockLocationJSON.getString("world"));
				return new Location(
						worldLocationRegenBlock,
						regenBlockLocationJSON.getDouble("x"),
						regenBlockLocationJSON.getDouble("y"),
						regenBlockLocationJSON.getDouble("z")
				);
			}
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur getRegenLocation: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
			return null;
		}
	}
	
	// (Optionnel) Retourne le nom de l’île, ou null si introuvable
	public String getIslandName(UUID islandId)
	{
		String sql = "SELECT island_name FROM islands WHERE island_id = ?;";
		try (PreparedStatement preparedStatement = this.connection.prepareStatement(sql))
		{
			preparedStatement.setString(1, islandId.toString());
			try (ResultSet resultSet = preparedStatement.executeQuery())
			{
				return resultSet.next() ? resultSet.getString("island_name") : null;
			}
		}
		catch (SQLException exeption)
		{
			this.console.setError("Erreur getIslandName: " + exeption.getMessage());
			if (this.database.isDisconnected())
			{
				this.database.connect();
			}
			//exeption.printStackTrace();
			return null;
		}
	}
}
