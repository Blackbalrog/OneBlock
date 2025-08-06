package fr.blackbalrog.oneblock.commands.subs.admin.update.actions;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.admin.update.UpdateAction;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.world.island.border.BorderIsland;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PrestigeAction implements UpdateAction
{
	
	private Console console = OneBlock.getInstance().getConsole();
	private String prefix = OneBlock.getInstance().getPrefix();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private DefaultConfiguration configurationPrestige = OneBlock.getInstance().getIslandPrestiges();
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	private DefaultConfiguration configuration = OneBlock.getInstance().getConfiguration();
	
	@Override
	public String name()
	{
		return "prestige";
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
		
		if (!player.hasPermission("oneblock.command.admin.update.prestige.*"))
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas la permission");
			return false;
		}
		
		if (args.length == 2)
		{
			Player target = Bukkit.getPlayer(args[0]);
			if (target == null)
			{
				player.sendMessage(this.prefix + "§7Le joueur n'est connecter");
				return false;
			}
			
			SessionIsland sessionIsland = this.sessionManager.getSessionIslandId(target.getUniqueId());
			BorderIsland borderIsland = new BorderIsland();
			
			int oldPrestige = sessionIsland.getPrestige();
			
			if (args[1].equalsIgnoreCase("up"))
			{
				sessionIsland.setPrestige(sessionIsland.getPrestige() + 1);
				int newSize = sessionIsland.getPrestige() <= 0
						? this.configuration.getInt("Island.default.size")
						: this.configurationPrestige.getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
				borderIsland.setBorder(player, sessionIsland.getCenterLocation(), newSize);
				
				this.getInformations(player, sessionIsland, oldPrestige);
				
				player.sendMessage(this.prefix + "§7Prestige augmenter pour §e" + target.getName());
				
				this.islandDatabase.upsertIsland(sessionIsland);
				return true;
			}
			
			else if (args[1].equalsIgnoreCase("down"))
			{
				sessionIsland.setPrestige(sessionIsland.getPrestige() - 1);
				int newSize = sessionIsland.getPrestige() <= 0
						? this.configuration.getInt("Island.default.size")
						: this.configurationPrestige.getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
				borderIsland.setBorder(player, sessionIsland.getCenterLocation(), newSize);
				
				this.getInformations(player, sessionIsland, oldPrestige);
				
				player.sendMessage(this.prefix + "§7Prestige d'île rétrograder pour §e" + target.getName());
				
				this.islandDatabase.upsertIsland(sessionIsland);
				return true;
			}
		}
		return false;
	}
	
	@Override
	public List<String> tabComplete(CommandSender sender, String[] args)
	{
		if (args.length == 1)
		{
			return Bukkit.getOnlinePlayers().stream()
					.map(Player::getName)
					.toList();
		}
		
		else if (args.length == 2)
		{
			return List.of("up", "down");
		}
		return List.of();
	}
	
	private void getInformations(Player player, SessionIsland sessionIsland, int oldPrestige)
	{
		
		String updateColor;
		List<String> list = new ArrayList<>();
		
		list.add("§8§m----------§r " + this.prefix + "§m----------");
		list.add("");
		list.add("§7§nInformations:");
		list.add("");
		
		int newPrestige = sessionIsland.getPrestige();
		if (newPrestige > oldPrestige)
		{
			updateColor = "§a";
		}
		else
		{
			updateColor = "§c";
		}
		
		list.add("§7Prestige d'île: §e" + oldPrestige + " §7-> " + updateColor + sessionIsland.getPrestige());
		
		int newSize = this.configurationPrestige.getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
		list.add("§7Taille:  §b" + newSize + "x" + newSize + " blocs");
		
		list.add("");
		list.add("§7île mis à niveau du préstige");
		list.add("");
		
		list.forEach(player::sendMessage);
	}
}
