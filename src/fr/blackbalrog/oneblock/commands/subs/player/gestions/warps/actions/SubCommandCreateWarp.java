package fr.blackbalrog.oneblock.commands.subs.player.gestions.warps.actions;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.warp.WarpAction;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class SubCommandCreateWarp implements WarpAction
{
	
	private Console console = OneBlock.getInstance().getConsole();
	private String prefix = OneBlock.getInstance().getPrefix();
	private IslandManager islandManager = new IslandManager();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	@Override
	public String name()
	{
		return "create";
	}
	
	@Override
	public boolean execute(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			this.console.setError(ConsoleMessage.isNotPlayer());
			return false;
		}
		
		Player player = (Player) sender;
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
		if (sessionPlayer == null) return false;
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		
		if (sessionIsland == null)
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas d'île");
			return false;
		}
		
		if (this.islandManager.getIslandAt(player.getLocation()) != sessionIsland)
		{
			player.sendMessage(this.prefix + "§7Se n'est pas vôtre île");
			return false;
		}
		
		if (args.length == 1)
		{
			
			if (sessionIsland.getSessionIslandMember().getRole(player.getUniqueId()) != Role.OWNER)
			{
				player.sendMessage(this.prefix + "§7Vous n'êtes pas le propriétaire de l'île");
				return false;
			}
			
			/**
			 * Faire la perm pour le nombre de warp créé
			 */
			
			String warpName = args[0];
			
			World world = player.getLocation().getWorld();
			
			double x = player.getLocation().getX();
			double y = player.getLocation().getY();
			double z = player.getLocation().getZ();
			float yaw = player.getLocation().getYaw();
			float pitch = player.getLocation().getPitch();
			
			/**
			 * Création du warp et ajouter aussi le mot de passe genre define-password
			 */
			//sessionIsland.getSessionIslandWarps().add(warpName, new Location(world, x, y, z, yaw, pitch));
			
			player.sendMessage(this.prefix + "§7Warp créé");
			return true;
		}
		return false;
	}
	
	@Override
	public List<String> tabComplete(CommandSender sender, String[] args)
	{
		return List.of();
	}
}
