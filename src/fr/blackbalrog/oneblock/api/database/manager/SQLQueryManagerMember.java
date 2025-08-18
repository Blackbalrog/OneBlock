package fr.blackbalrog.oneblock.api.database.manager;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SQLQueryManagerMember
{
	
	private Console console = OneBlock.getInstance().getConsole();
	
	// Méthode pour générer la requête SQL à partir des données d'un Island
	public String updateQueryIslandMember(UUID member, SessionIsland sessionIsland)
	{
		// Conversion des locations en JSON
		JSONObject permissions = new JSONObject();
		for (Map.Entry<UUID, Map<Permissions, Boolean>> entry : sessionIsland.getSessionIslandMember().getPermissionMemberMap().entrySet())
		{
			UUID playerUUID = entry.getKey();
			Map<Permissions, Boolean> permissionMap = entry.getValue();
			
			// Pour chaque joueur, créer un objet JSON avec les permissions
			JSONObject playerPermissionsJson = new JSONObject();
			for (Map.Entry<Permissions, Boolean> permissionEntry : permissionMap.entrySet())
			{
				playerPermissionsJson.put(permissionEntry.getKey().name(), permissionEntry.getValue());
			}
			
			// Ajouter cet objet de permissions à l'objet principal avec l'UUID du joueur
			permissions.put(playerUUID.toString(), playerPermissionsJson);
		}
		
		// Création de la requête SQL avec les données sous forme de JSON
		return "UPDATE island_members SET "
				+ "island_id = '" + sessionIsland.getIslandId() + "', "
				+ "member_uuid = '" + member.toString() + "', "
				+ "role = '" + sessionIsland.getSessionIslandMember().getRole(member) + "', "
				+ "permissions = '" + escapeSql(permissions.toString()) + "' "  // Échapper les caractères spéciaux
				+ "WHERE island_id = '" + sessionIsland.getIslandId() + "' AND member_uuid = '" + member.toString() + "';";
	}
	
	// Méthode pour échapper les caractères spéciaux dans une chaîne SQL
	private String escapeSql(String value)
	{
		if (value != null) return value.replace("'", "''");
		return null;
	}
	
	// Méthode pour sauvegarder ou mettre à jour la requête SQL dans un fichier
	public void saveQueryIslandMemberToFile(UUID member, SessionIsland sessionIsland)
	{
		String query = this.updateQueryIslandMember(member, sessionIsland);
		
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Island_Members");
		Path filePath = dataFolderPath.resolve(sessionIsland.getIslandId() + ".sql");
		
		try
		{
			// Créer le dossier si nécessaire
			if (Files.notExists(dataFolderPath))
			{
				Files.createDirectories(dataFolderPath);
				this.console.setDebug("Répertoire 'Data_Island_Members' créé avec succès");
			}
			
			// Lire les lignes existantes dans le fichier
			List<String> lines = Files.exists(filePath) ? Files.readAllLines(filePath, StandardCharsets.UTF_8) : new ArrayList<>();
			boolean found = false;
			
			// Vérifier si une requête pour cette île existe déjà
			for (int i = 0; i < lines.size(); i++)
			{
				if (lines.get(i).contains("WHERE island_id = '" + sessionIsland.getIslandId() + "'") && lines.get(i).contains("UPDATE island_members"))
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
			//this.console.setDebug("Requête SQL mise à jour avec succès dans le fichier " + sessionIsland.getIslandId() + "'.sql'");
			
		}
		catch (IOException exception)
		{
			exception.printStackTrace();
		}
	}
	
	/**
	 * @apiNote Supprime les actions du membre dans le fichier
	 */
	public void deleteActionSQLMemberFromFile(SessionIsland sessionIsland, UUID member)
	{
		// Définir le chemin du fichier SQL pour les membres
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Island_Members");
		Path filePath = dataFolderPath.resolve(sessionIsland.getIslandId() + ".sql");
		
		try
		{
			if (Files.exists(filePath))
			{
				List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
				List<String> updatedLines = new ArrayList<>();
				
				// Parcourir chaque ligne du fichier et ajouter les lignes qui ne concernent pas ce membre
				for (String line : lines)
				{
					if (!line.contains("member_uuid = '" + member.toString() + "'"))
					{
						updatedLines.add(line);  // Ajoute la ligne qui ne correspond pas au membre
					}
				}
				
				// Écrire les lignes mises à jour dans le fichier
				Files.write(filePath, updatedLines, StandardCharsets.UTF_8);
				//this.console.setDebug("Actions pour le membre avec UUID " + member + " supprimées avec succès dans le fichier");
			}
			else
			{
				this.console.setError("Le fichier pour le membre avec UUID " + member + " n'existe pas");
			}
		}
		catch (IOException exception)
		{
			this.console.setError("Erreur lors de la suppression des actions pour le membre avec UUID " + member + " dans le fichier");
			exception.printStackTrace();
		}
	}
	
	
	// Méthode pour lire et afficher le contenu du fichier SQL
	public void displayQueriesIslandMemberFromFile(SessionIsland sessionIsland)
	{
		Path dataFolderPath = OneBlock.getInstance().getDataFolder().toPath().resolve("Data_Island_Members");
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
