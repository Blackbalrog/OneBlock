package fr.blackbalrog.oneblock.commands.subs.player.island;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class SubCommandInfoIsland implements SubCommandPlayer
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	private DefaultConfiguration configurationLevel = OneBlock.getInstance().getIslandLevel();
	private DefaultConfiguration configurationPrestige = OneBlock.getInstance().getIslandPrestiges();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private Console console = OneBlock.getInstance().getConsole();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	
	@Override
	public String getName()
	{
		return "info";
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
		
		if (args.length == 0)
		{
			SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
			
			if (!sessionPlayer.hasIsland())
			{
				player.sendMessage(this.prefix + "§7Vous n'avez pas d'île");
				return false;
			}
			
			SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
			this.displayIslandInfo(player, sessionIsland);
		}
		else
		{
			String targetName = args[0];
			Player target = Bukkit.getPlayer(targetName);
			
			if (target == null)
			{
				player.sendMessage(this.prefix + "§7Le joueur n'est pas connecter");
				return false;
			}
			
			SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(target.getUniqueId());
			
			if (!sessionPlayer.hasIsland())
			{
				player.sendMessage(this.prefix + "§7Le joueur n'a pas d'île.");
				return false;
			}
			
			SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
			this.displayIslandInfo(player, sessionIsland);
		}
		
		return true;
	}
	
	private void displayIslandInfo(Player player, SessionIsland sessionIsland)
	{
		List<UUID> membersFromDatabase = this.islandMemberDatabase.getMembersForIsland(sessionIsland.getIslandId());
		
		StringBuilder stringBuilder = new StringBuilder();
		int count = 0;
		int totalMembers = membersFromDatabase.size();
		
		for (UUID uuid : membersFromDatabase)
		{
			OfflinePlayer member = Bukkit.getOfflinePlayer(uuid);
			stringBuilder.append(member.getName());
			
			if (count < totalMembers - 1)
			{
				stringBuilder.append("§7, §b");
			}
			count++;
		}
		
		String memberNames = stringBuilder.toString();
		
		player.sendMessage("§8§m----------§r " + prefix + "§m----------");
		player.sendMessage("");
		player.sendMessage("§7§nInformations:");
		player.sendMessage("");
		player.sendMessage("");
		player.sendMessage("§7Nom de l'île:§n   §r" + sessionIsland.getIslandName());
		player.sendMessage("");
		
		if (sessionIsland.getPrestige() == this.configurationPrestige.getConfigurationSection("Island.Prestiges").getKeys(false).size())
		{
			player.sendMessage("§7Prestige:§n       §bMAX");
		}
		else if (sessionIsland.getPrestige() > 0)
		{
			player.sendMessage("§7Prestige:§n       §b" + sessionIsland.getPrestige());
		}
		else if (sessionIsland.getPrestige() <= 0)
		{
			player.sendMessage();
		}
		
		if (sessionIsland.getLevel() == this.configurationLevel.getConfigurationSection("Level").getKeys(false).size())
		{
			player.sendMessage("§7Niveau(x):§n      §bMAX");
		}
		else
		{
			player.sendMessage("§7Niveau(x):§n      §b" + sessionIsland.getLevel());
		}
		
		int nextLevel = this.configurationLevel.getInt("Level." + (sessionIsland.getLevel() + 1) + ".required.generator.break");
		player.sendMessage("§7Block casser:§n §b" + sessionIsland.getCountBreakBlockGenerator() + "§7/§3" + nextLevel);
		
		int size = sessionIsland.getIslandSize().getBlockX();
		
		player.sendMessage("§7Taille:§n           §b" + size + "x" + size);
		
		player.sendMessage("§7Membres:§n       §b" + memberNames);
		player.sendMessage("");
	}
	
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		if (args.length == 1)
		{
			return Bukkit.getOnlinePlayers().stream()
					.map(Player::getName)
					.toList();
		}
		return List.of();
	}
}
