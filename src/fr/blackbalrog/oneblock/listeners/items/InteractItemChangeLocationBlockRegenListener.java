package fr.blackbalrog.oneblock.listeners.items;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.builder.items.OneBlockItems;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.OneBlockWorldManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class InteractItemChangeLocationBlockRegenListener implements Listener
{

	private String prefix = OneBlock.getInstance().getPrefix();
	private IslandManager islandManager = new IslandManager();
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	@EventHandler
	public void onInteract(PlayerInteractEvent event)
	{
	
		Player player = event.getPlayer();
		
		if (event.getItem() == null) return;
		
		ItemStack item = new OneBlockItems().itemBlockRegen();
		
		if (item.getItemMeta() == null || !item.hasItemMeta()) return;
		
		if (event.getItem().isSimilar(item))
		{
			World world = Bukkit.getWorld(OneBlockWorldManager.WORLD_NAME);
			if (world == null) return;
			
			SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
			if (sessionPlayer == null) return;
			
			SessionIsland islandAt = this.islandManager.getIslandAt(player.getLocation());
			if (islandAt == null) return;
			
			if (islandAt != sessionPlayer.getSessionIsland())
			{
				player.sendMessage(this.prefix + "§7Vous ne faite pas partit de cette île");
				return;
			}
			
			int x = event.getClickedBlock().getX();
			int y = event.getClickedBlock().getY();
			int z = event.getClickedBlock().getZ();
			
			Location locationBlockRegen = new Location(world, x, y, z);
			
			islandAt.setLocationBlockRegen(locationBlockRegen);
			player.getInventory().remove(item);
			
			player.sendMessage(this.prefix + "§7Vous venez de changer l'emplacement du block de regénération de vôtre île");
			
			this.islandDatabase.upsertIsland(islandAt);
		}
	}
}
