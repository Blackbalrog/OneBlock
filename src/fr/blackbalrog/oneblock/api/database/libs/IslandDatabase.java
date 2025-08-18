package fr.blackbalrog.oneblock.api.database.libs;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.database.builder.ADatabase;
import fr.blackbalrog.oneblock.api.database.builder.DatabaseBuilder;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;

public class IslandDatabase extends ADatabase
{
	
	public void createTable()
	{
		
		new DatabaseBuilder("islands")
				.addStatement("CREATE TABLE IF NOT EXISTS {table} (island_id CHAR(36) PRIMARY KEY)")
				
				.addStatement("ALTER TABLE {table} ADD COLUMN owner_uuid            CHAR(36)    NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN island_name           VARCHAR(36) NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN level                 INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN break_block           INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN prestiges             INT         NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN center_location       TEXT        NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN home_location         TEXT        NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN regen_location        TEXT        NOT NULL")
				.addStatement("ALTER TABLE {table} ADD COLUMN created_at TIMESTAMP  DEFAULT     CURRENT_TIMESTAMP")
				
				.addStatement("ALTER TABLE {table} ADD UNIQUE KEY idx_owner (owner_uuid)")
				.build();
	}
	
	public SessionIsland loadIsland(UUID islandId)
	{
		final String sql = """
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
		
		try
		{
			return super.withConnectionRetry(conn -> {
				try (PreparedStatement preparedStatement = conn.prepareStatement(sql))
				{
					preparedStatement.setString(1, islandId.toString());
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						
						// récupérer / créer la session island
						SessionIsland sessionIsland = super.getSessionManager().getSessionIslandId(islandId);
						if (sessionIsland == null)
						{
							super.getSessionManager().createSessionIslandId(islandId);
							sessionIsland = super.getSessionManager().getSessionIslandId(islandId);
							sessionIsland.setIslandId(islandId);
						}
						
						if (!resultSet.next())
						{
							return sessionIsland; // pas d'entry DB -> on retourne la session (vide)
						}
						
						// champs simples
						sessionIsland.setOwner(UUID.fromString(resultSet.getString("owner_uuid")));
						sessionIsland.setIslandName(resultSet.getString("island_name"));
						sessionIsland.setLevel(resultSet.getInt("level"));
						sessionIsland.setCountBreakBlockGenerator(resultSet.getInt("break_block"));
						sessionIsland.setPrestige(resultSet.getInt("prestiges"));
						
						// taille (moitié rayon)
						int size = sessionIsland.getPrestige() == 0
								? super.getConfiguration().getInt("Island.default.size")
								: OneBlock.getInstance().getIslandPrestiges().getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
						sessionIsland.setIslandSize(size / 2);
						
						// center_location
						{
							var json = new JSONObject(resultSet.getString("center_location"));
							sessionIsland.setCenterLocation(
									Bukkit.getWorld(json.getString("world")),
									json.getDouble("x"),
									json.getDouble("y"),
									json.getDouble("z"),
									(float) json.getDouble("yaw"),
									(float) json.getDouble("pitch")
							);
						}
						
						// home_location
						{
							var json = new JSONObject(resultSet.getString("home_location"));
							sessionIsland.setHomeLocation(new org.bukkit.Location(
									Bukkit.getWorld(json.getString("world")),
									json.getDouble("x"),
									json.getDouble("y"),
									json.getDouble("z"),
									(float) json.getDouble("yaw"),
									(float) json.getDouble("pitch")
							));
						}
						
						// regen_location
						{
							var json = new JSONObject(resultSet.getString("regen_location"));
							sessionIsland.setLocationBlockRegen(new org.bukkit.Location(
									Bukkit.getWorld(json.getString("world")),
									json.getInt("x"),
									json.getInt("y"),
									json.getInt("z")
							));
						}
						
						return sessionIsland;
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur loadIsland: " + exeption.getMessage());
			return null;
		}
	}
	
	public void upsertIsland(SessionIsland sessionIsland)
	{
		final String sql = """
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
	          owner_uuid      = VALUES(owner_uuid),
	          island_name     = VALUES(island_name),
	          level           = VALUES(level),
	          break_block     = VALUES(break_block),
	          prestiges       = VALUES(prestiges),
	          center_location = VALUES(center_location),
	          home_location   = VALUES(home_location),
	          regen_location  = VALUES(regen_location);
	    """;
		
		try
		{
			super.withConnectionRetry(connection -> {
				try (PreparedStatement preparedStatement = connection.prepareStatement(sql))
				{
					preparedStatement.setString(1, sessionIsland.getIslandId().toString());
					preparedStatement.setString(2, sessionIsland.getOwnerUuid().toString());
					preparedStatement.setString(3, sessionIsland.getIslandName());
					preparedStatement.setInt(4, sessionIsland.getLevel());
					preparedStatement.setInt(5, sessionIsland.getCountBreakBlockGenerator());
					preparedStatement.setInt(6, sessionIsland.getPrestige());
					
					// JSON center
					JSONObject json = new JSONObject()
							.put("world", sessionIsland.getCenterLocation().getWorld().getName())
							.put("x", sessionIsland.getCenterLocation().getX())
							.put("y", sessionIsland.getCenterLocation().getY())
							.put("z", sessionIsland.getCenterLocation().getZ())
							.put("yaw", sessionIsland.getCenterLocation().getYaw())
							.put("pitch", sessionIsland.getCenterLocation().getPitch());
					preparedStatement.setString(7, json.toString());
					
					// JSON home
					json = new JSONObject()
							.put("world", sessionIsland.getHomeLocation().getWorld().getName())
							.put("x", sessionIsland.getHomeLocation().getX())
							.put("y", sessionIsland.getHomeLocation().getY())
							.put("z", sessionIsland.getHomeLocation().getZ())
							.put("yaw", sessionIsland.getHomeLocation().getYaw())
							.put("pitch", sessionIsland.getHomeLocation().getPitch());
					preparedStatement.setString(8, json.toString());
					
					// JSON regen
					json = new JSONObject()
							.put("world", sessionIsland.getLocationBlockRegen().getWorld().getName())
							.put("x", sessionIsland.getLocationBlockRegen().getX())
							.put("y", sessionIsland.getLocationBlockRegen().getY())
							.put("z", sessionIsland.getLocationBlockRegen().getZ());
					preparedStatement.setString(9, json.toString());
					
					preparedStatement.executeUpdate();
					return null;
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur upsertIsland: " + exeption.getMessage());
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
			if (!Files.exists(filePath))
			{
				super.getConsole().setError("Le fichier SQL pour l'île " + islandId + " n'existe pas");
				return;
			}
			
			// Lis et filtre
			List<String> queries = Files.readAllLines(filePath, StandardCharsets.UTF_8)
					.stream()
					.map(String::trim)
					.filter(filter -> !filter.isEmpty() && !filter.startsWith("--") && !filter.startsWith("#"))
					.toList();
			
			if (queries.isEmpty())
			{
				super.getConsole().setDebug("Aucune requête à exécuter pour l'île " + islandId);
				return;
			}
			
			// Option: retry 1x si la connexion est morte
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
			super.getConsole().setError("sendFromFileToDatabase(" + islandId + "): " + exeption.getMessage());
		}
	}
	
	
	/**
	 * Supprime une île (cascades sur island_members)
	 */
	public void deleteIsland(UUID islandId)
	{
		new DatabaseBuilder().deleteLine("islands", "island_id", islandId);
	}
	
	/**
	 * Retourne tous les UUID des îles existantes
	 */
	public List<UUID> getAllIslandIds()
	{
		List<UUID> list = new ArrayList<>();
		String sql = "SELECT island_id FROM islands;";
		
		try (Connection connection = super.getDatabase().getConnection();
		     Statement statement = connection.createStatement();
		     ResultSet resultSet = statement.executeQuery(sql))
		{
			
			while (resultSet.next())
			{
				list.add(UUID.fromString(resultSet.getString(1)));
			}
			
			if (list.isEmpty())
			{
				super.getConsole().setDebug("Aucune île trouvée dans la base de données");
			}
		}
		catch (SQLException exception)
		{
			super.getConsole().setError("Erreur getAllIslandIds: " + exception.getMessage());
			if (super.getDatabase().isDisconnected())
			{
				super.getDatabase().connect();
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
		return  new DatabaseBuilder().getUUID("islands", "island_id", "owner_uuid", islandId);
	}
	
	// Retourne le level de l'île, ou -1 si introuvable
	public int getLevel(UUID islandId)
	{
		return new DatabaseBuilder().getInt("islands", "island_id",  "level", islandId);
	}
	
	// Retourne la Location du center, ou null si introuvable
	public Location getCenterLocation(UUID islandId)
	{
		return new DatabaseBuilder().getLocation("islands", "island_id", "center_location", islandId);
	}
	
	// Retourne la Location du home, ou null si introuvable
	public Location getHomeLocation(UUID islandId)
	{
		return new DatabaseBuilder().getLocation("islands", "island_id", "home_location", islandId);
	}
	
	// Retourne la Location du bloc de régénération, ou null si introuvable
	public Location getRegenLocation(UUID islandId)
	{
		return new DatabaseBuilder().getLocation("islands", "island_id", "regen_location", islandId);
	}
	
	// (Optionnel) Retourne le nom de l’île, ou null si introuvable
	public String getIslandName(UUID islandId)
	{
		return new DatabaseBuilder().getString("islands", "island_id", "island_name", islandId);
	}
}
