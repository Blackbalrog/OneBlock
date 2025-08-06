package fr.blackbalrog.oneblock.listeners.island.protections.entity;

import fr.blackbalrog.oneblock.api.manager.IslandManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

public class ProtectionExplosionListener implements Listener
{
	
	private IslandManager islandManager = new IslandManager();
	
	@EventHandler
	public void onExplosion(EntityExplodeEvent event)
	{
		event.blockList().removeIf(block -> this.islandManager.getIslandAt(block.getLocation()) != null);
	}
}
