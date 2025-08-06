package fr.blackbalrog.oneblock.listeners.island.protections.player;


import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.listener.manager.ProtectionService;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class ProtectionBlockPlaceListener implements Listener
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent event)
	{
		if (ProtectionService.can(event.getPlayer(), event.getBlock().getLocation(), Permissions.BLOCK_PLACE))
		{
			event.setCancelled(false);
		}
		else
		{
			event.setCancelled(true);
			event.getPlayer().sendMessage(this.prefix + "§cVous n'avez pas la permission de poser des blocs ici !");
		}
	}
}