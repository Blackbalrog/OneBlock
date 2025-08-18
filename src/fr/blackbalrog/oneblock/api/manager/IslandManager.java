package fr.blackbalrog.oneblock.api.manager;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.world.OneBlockWorldManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.UUID;

public class IslandManager
{
	
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	
	/**
	 * Retourne l'île dont la zone contient la location, ou null.
	 * On parcourt d'abord les sessions actives, puis toutes les îles persistées.
	 */
	public SessionIsland getIslandAt(Location location)
	{
		if (location == null || location.getWorld() == null) return null;
		
		World world = location.getWorld();
		if (!world.getName().equals(OneBlockWorldManager.WORLD_NAME)) return null;
		
		// Vérifie les sessions actives d'îles
		for (SessionIsland sessionIsland : this.sessionManager.getSessionIslandIdMap().values())
		{
			if (this.isInsideIsland(sessionIsland, location))
			{
				return sessionIsland;
			}
		}
		
		// Recherche dans la base de données pour les îles persistées
		for (UUID islandId : this.islandDatabase.getAllIslandIds())
		{
			this.sessionManager.createSessionIslandId(islandId);
			SessionIsland sessionIsland = this.islandDatabase.loadIsland(islandId);
			
			if (sessionIsland != null && this.isInsideIsland(sessionIsland, location))
			{
				return sessionIsland;
			}
		}
		return null;
	}
	
	private boolean isInsideIsland(SessionIsland sessionIsland, Location location)
	{
		// Vérifie si la session de l'île et son centre sont valides
		if (sessionIsland == null || sessionIsland.getCenterLocation() == null)
		{
			return false;
		}
		
		// Récupérer le centre de l'île
		Location center = sessionIsland.getCenterLocation();
		
		// Récupérer la taille de l'île
		Vector size = sessionIsland.getIslandSize();
		if (size == null)
		{
			return false;  // Retourne false si la taille de l'île n'est pas définie
		}
		
		// Taille de l'île sur les axes X et Z
		int sx = size.getBlockX();
		int sz = size.getBlockZ();
		
		// Calculer les coins de l'île
		int xMin = center.getBlockX() - sx;  // Coin inférieur gauche sur l'axe X
		int xMax = center.getBlockX() + sx;  // Coin supérieur droit sur l'axe X
		int zMin = center.getBlockZ() - sz;  // Coin inférieur gauche sur l'axe Z
		int zMax = center.getBlockZ() + sz;  // Coin supérieur droit sur l'axe Z
		
		// Vérifier si la position du joueur est à l'intérieur des limites de l'île (X et Z)
		boolean insideX = location.getBlockX() >= xMin && location.getBlockX() <= xMax;
		boolean insideZ = location.getBlockZ() >= zMin && location.getBlockZ() <= zMax;
		
		return insideX && insideZ;  // Retourner true si le joueur est dans les limites de l'île
	}
	
	public void deleteIslandArea(Location center, int radius)
	{
		OneBlock.getInstance().getDeleteIslandManager().addMapDeleteIsland(center, radius);
		
		World world   = center.getWorld();
		int centerX   = center.getBlockX();
		int centerZ   = center.getBlockZ();
		int maxHeight = world.getMaxHeight() - 1;
		
		new BukkitRunnable()
		{
			// pointeurs pour itérer x -> z -> y
			int x = -radius;
			int y = maxHeight;
			int z = -radius;
			final int batchSize = 1000; // blocs max supprimés par tick
			
			@Override
			public void run()
			{
				int count = 0;
				
				// tant qu'on n'a pas atteint batchSize et qu'il reste des couches
				while (count < batchSize && y >= 0)
				{
					// on ne s'intéresse qu'aux blocs dans le disque
					if (x * x + z * z <= radius * radius)
					{
						Block b = world.getBlockAt(centerX + x, y, centerZ + z);
						// on supprime seulement si ce n'est pas déjà de l'air
						if (b.getType() != Material.AIR)
						{
							b.setType(Material.AIR, false);
							count++;
						}
					}
					// avancée dans la grille: x -> z -> y
					x++;
					if (x > radius)
					{
						x = -radius;
						z++;
						if (z > radius)
						{
							z = -radius;
							y--;
						}
					}
				}
				
				if (y < 0)
				{
					OneBlock.getInstance().getDeleteIslandManager().heDeleteIt(center);
					this.cancel();
				}
			}
		}.runTaskTimer(OneBlock.getInstance(), 0L, 1L);
	}
}
