package fr.blackbalrog.oneblock.listeners.island.protections.player;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.listener.manager.ProtectionService;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

public class ProtectionInteractListener implements Listener
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@EventHandler
	public void onInteract(PlayerInteractEvent event)
	{
		if (event.getClickedBlock() != null)
		{
			if (ProtectionService.can(event.getPlayer(), event.getClickedBlock().getLocation(), Permissions.INTERACT))
			{
				event.setCancelled(false);
			}
			else
			{
				event.setCancelled(true);
				event.getPlayer().sendMessage(this.prefix + "§cVous n'avez pas la permission d'interagir ici !");
			}
		}
	}
}
