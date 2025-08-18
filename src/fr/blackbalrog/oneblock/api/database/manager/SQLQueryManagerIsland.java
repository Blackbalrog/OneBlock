package fr.blackbalrog.oneblock.api.database.manager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import org.json.JSONObject;

public class SQLQueryManagerIsland
{
	
	private Console console = OneBlock.getInstance().getConsole();

	// Méthode pour générer la requête SQL à partir des données d'un Island
	public String updateQueryIsland(SessionIsland sessionIsland)
	{
		// Conversion des locations en JSON
		JSONObject centerLocationJson = new JSONObject()
				.put("world", sessionIsland.getCenterLocation().getWorld().getName())
				.put("x", sessionIsland.getCenterLocation().getX())
				.put("y", sessionIsland.getCenterLocation().getY())
				.put("z", sessionIsland.getCenterLocation().getZ())
				.put("yaw", sessionIsland.getCenterLocation().getYaw())
				.put("pitch", sessionIsland.getCenterLocation().getPitch());
		
		JSONObject homeLocationJson = new JSONObject()
				.put("world", sessionIsland.getHomeLocation().getWorld().getName())
				.put("x", sessionIsland.getHomeLocation().getX())
				.put("y", sessionIsland.getHomeLocation().getY())
				.put("z", sessionIsland.getHomeLocation().getZ())
				.put("yaw", sessionIsland.getHomeLocation().getYaw())
				.put("pitch", sessionIsland.getHomeLocation().getPitch());
		
		JSONObject regenLocationJson = new JSONObject()
				.put("world", sessionIsland.getLocationBlockRegen().getWorld().getName())
				.put("x", sessionIsland.getLocationBlockRegen().getX())
				.put("y", sessionIsland.getLocationBlockRegen().getY())
				.put("z", sessionIsland.getLocationBlockRegen().getZ());
		
		// Échapper les caractères spéciaux dans les chaînes JSON pour éviter les erreurs SQL
		String escapedCenterLocation = escapeSql(centerLocationJson.toString());
		String escapedHomeLocation = escapeSql(homeLocationJson.toString());
		String escapedRegenLocation = escapeSql(regenLocationJson.toString());
		
		// Création de la requête SQL avec les données de localisation sous forme de JSON
		return "UPDATE islands SET "
				+ "island_id = '" + sessionIsland.getIslandId().toString() + "', "
				+ "owner_uuid = '" + sessionIsland.getOwnerUuid().toString() + "', "
				+ "island_name = '" + sessionIsland.getIslandName() + "', "
				+ "level = " + sessionIsland.getLevel() + ", "
				+ "break_block = " + sessionIsland.getCountBreakBlockGenerator() + ", "
				+ "prestiges = " + sessionIsland.getPrestige() + ", "
				+ "center_location = '" + escapedCenterLocation + "', "
				+ "home_location = '" + escapedHomeLocation + "', "
				+ "regen_location = '" + escapedRegenLocation + "' "
				+ "WHERE island_id = '" + sessionIsland.getIslandId() + "';";
	}
	
	// Méthode pour échapper les caractères spéciaux dans une chaîne SQL
	private String escapeSql(String value)
	{
		if (value == null)
		{
			return null;
		}
		return value.replace("'", "''");  // Remplace les apostrophes par deux apostrophes (SQL escape)
	}
	
	// Méthode pour sauvegarder ou mettre à jour la requête SQL dans un fichier
	public void saveQueryIslandToFile(SessionIsland sessionIsland)
	{
		String query = this.updateQueryIsland(sessionIsland);
		
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Islands");
		Path filePath = dataFolderPath.resolve(sessionIsland.getIslandId().toString() + ".sql");
		
		try
		{
			// Créer le dossier si nécessaire
			if (Files.notExists(dataFolderPath))
			{
				Files.createDirectories(dataFolderPath);
				this.console.setDebug("Répertoire 'Data_Islands' créé avec succès");
			}
			
			// Lire les lignes existantes dans le fichier
			List<String> lines = Files.exists(filePath) ? Files.readAllLines(filePath, StandardCharsets.UTF_8) : new ArrayList<>();
		
			boolean found = false;
			// Vérifier si une requête pour cette île existe déjà
			for (int i = 0; i < lines.size(); i++)
			{
				if (lines.get(i).contains("WHERE island_id = '" + sessionIsland.getIslandId() + "'") && lines.get(i).contains("UPDATE islands"))
				{
					lines.set(i, query);  // Met à jour la ligne existante avec la nouvelle requête
					found = true;
					break;
				}
			}
			
			// Si la requête n'est pas trouvée, l'ajouter à la fin
			if (!found)
			{
				lines.add(query);
			}
			
			// Écrire les lignes mises à jour dans le fichier
			Files.write(filePath, lines, StandardCharsets.UTF_8);
			//this.console.setDebug("Requête SQL mise à jour avec succès dans le fichier '" + sessionIsland.getIslandId() + ".sql'");
			
		}
		catch (IOException exception)
		{
			exception.printStackTrace();
		}
	}
	
	/**
	 * @apiNote Supprime les actions du membre dans le fichier
	 */
	public void deleteActionSQLIslandFromFile(SessionIsland sessionIsland)
	{
		// Définir le chemin du fichier SQL pour les membres
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Islands");
		Path filePath = dataFolderPath.resolve(sessionIsland.getIslandId() + ".sql");
		
		try
		{
			if (Files.exists(filePath))
			{
				List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
				List<String> updatedLines = new ArrayList<>();
				
				for (String line : lines)
				{
					if (!line.contains("island_id = '" + sessionIsland.getIslandId().toString() + "'"))
					{
						updatedLines.add(line);
					}
				}
				
				Files.write(filePath, updatedLines, StandardCharsets.UTF_8);
				//this.console.setDebug("Actions pour l'uuid de l'île " + sessionIsland.getIslandId().toString() + " supprimées avec succès dans le fichier");
			}
			else
			{
				//this.console.setError("Le fichier pour l'uuid de l'île " + sessionIsland.getIslandId().toString() + " n'existe pas");
			}
		}
		catch (IOException exception)
		{
			this.console.setError("Erreur lors de la suppression des actions pour l'île avec UUID " + sessionIsland.getIslandId().toString() + " dans le fichier");
			exception.printStackTrace();
		}
	}
	
	// Méthode pour lire et afficher le contenu du fichier SQL
	public void displayQueriesIslandFromFile(SessionIsland sessionIsland)
	{
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Islands");
		Path filePath = dataFolderPath.resolve(sessionIsland.getIslandId() + ".sql");
		
		try
		{
			if (Files.exists(filePath))
			{
				List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
				for (String line : lines)
				{
					System.out.println(line);  // Affiche chaque requête SQL
				}
			}
			else
			{
				this.console.setError("Le fichier SQL " + sessionIsland.getIslandId() + "'.sql' n'existe pas");
			}
		}
		catch (IOException exception)
		{
			exception.printStackTrace();
		}
	}
}
