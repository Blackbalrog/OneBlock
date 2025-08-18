package fr.blackbalrog.oneblock.api.manager;

import fr.blackbalrog.oneblock.OneBlock;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @apiNote Lors de la suppression de l'île du joueur défini AtomicBoolean sur true pour bloquer la position
 * Afin d'éviter que qu'un autre joueur puisse créé son île sur une île en cours de suppression
 * Cela inclu le faite que lorsque le serveur redémarre un fichier reprend le relai afin de terminer la tâche de suppression des îles
 */
public class DeleteIslandManager
{
	
	private Map<Location, AtomicBoolean> mapDelete = new HashMap();
	private File file;
	
	public DeleteIslandManager()
	{
		this.file = new File(OneBlock.getInstance().getDataFolder(), "delete_temp.yml");
	}
	
	public void addMapDeleteIsland(Location center, int radius)
	{
		FileConfiguration configuration = this.getConfiguration();
		
		int slot = configuration.getKeys(false).size();
		
		slot = slot != 0 ? slot +1 : 0;
		
		configuration.set(slot + ".world", center.getWorld().getName());
		configuration.set(slot + ".x", center.getX());
		configuration.set(slot + ".z", center.getZ());
		configuration.set(slot + ".radius", radius);
		
		try
		{
			configuration.save(this.file);
		}
		catch (IOException exeption)
		{
			throw new RuntimeException(exeption);
		}
		
		this.mapDelete.put(center, new AtomicBoolean(true));
	}
	
	/**
	 * @apiNote une fois l'île supprimer
	 */
	public void heDeleteIt(Location center)
	{
		for (Map.Entry<Location, AtomicBoolean> entry : this.mapDelete.entrySet())
		{
			if (entry.getKey() == center)
			{
				FileConfiguration configuration = this.getConfiguration();
				
				for (String key : configuration.getKeys(false))
				{
					int slot = Integer.parseInt(key);
					if (configuration.getString(slot + ".world") == center.getWorld().getName()
						&& configuration.getInt(slot + ".x") == center.getX()
						&& configuration.getInt(slot + ".z") == center.getZ())
					{
						configuration.set(key, null);
						
						try
						{
							configuration.save(this.file);
						}
						catch (IOException exeption)
						{
							throw new RuntimeException(exeption);
						}
					}
				}
				entry.getValue().set(false);
			}
		}
		this.mapDelete.remove(center);
	}
	
	/**
	 * @apiNote en train de supprimer l'île
	 */
	public boolean byTrainDeleteIsland(Location center)
	{
		for (Map.Entry<Location, AtomicBoolean> entry : this.mapDelete.entrySet())
		{
			if (entry.getKey() == center)
			{
				return entry.getValue().get();
			}
		}
		return false;
	}

	public Map<Location, AtomicBoolean> getMapDelete()
	{
		return this.mapDelete;
	}
	
	public FileConfiguration getConfiguration()
	{
		return YamlConfiguration.loadConfiguration(this.file);
	}
	
}
