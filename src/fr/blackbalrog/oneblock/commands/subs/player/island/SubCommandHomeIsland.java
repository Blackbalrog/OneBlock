package fr.blackbalrog.oneblock.commands.subs.player.island;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.island.border.BorderIsland;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class SubCommandHomeIsland implements SubCommandPlayer
{
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private String prefix = OneBlock.getInstance().getPrefix();
	private Console console = OneBlock.getInstance().getConsole();
	private DefaultConfiguration configurationPrestiges = OneBlock.getInstance().getIslandPrestiges();
	private DefaultConfiguration configuration = OneBlock.getInstance().getConfiguration();
	@Override
	public String getName()
	{
		return "home";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			this.console.setError(ConsoleMessage.isNotPlayer());
			return false;
		}
		
		Player player = (Player) sender;
		UUID playerId = player.getUniqueId();
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
		
		if (sessionPlayer == null)
		{
			player.sendMessage(this.prefix + "§7Votre session n'a pas été correctement initialisée");
			return false;
		}
		
		if (!sessionPlayer.hasIsland())
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas d'île");
			return false;
		}
		
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();

		player.teleport(sessionIsland.getHomeLocation());
		
		int size = sessionIsland.getPrestige() == 0
				? this.configuration.getInt("Island.default.size")
				: this.configurationPrestiges.getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
				
		new BorderIsland().setBorder(player, sessionIsland.getCenterLocation(), size);
		
		boolean isOwner = sessionIsland.getOwnerUuid().equals(playerId);
		String ileName = sessionIsland.getIslandName();
		player.sendMessage(prefix + "§7Téléporté vers " + (isOwner ? "votre île" : "l'île de §b" + ileName));
		return true;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		return List.of();
	}
}
