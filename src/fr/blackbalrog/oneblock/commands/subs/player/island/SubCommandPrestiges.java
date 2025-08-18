package fr.blackbalrog.oneblock.commands.subs.player.island;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.manager.SQLQueryManagerIsland;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.island.border.BorderIsland;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.List;

public class SubCommandPrestiges implements SubCommandPlayer
{
	
	private Console console = OneBlock.getInstance().getConsole();
	private String prefix = OneBlock.getInstance().getPrefix();
	private DefaultConfiguration configurationPrestiges = OneBlock.getInstance().getIslandPrestiges();
	private Economy economy = OneBlock.getEconomy();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	@Override
	public String getName()
	{
		return "prestige";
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
		
		// Vérifier qu'il a une île avant de lancer tous ça
		// ...
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
		
		if (!sessionPlayer.hasIsland())
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas d'île");
			return false;
		}
		
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
		
		if (sessionIslandMember.getRole(player.getUniqueId()) != Role.OWNER)
		{
			player.sendMessage(this.prefix + "§7Vous n'êtes pas le propriétaire de cette l'île");
			return false;
		}
		
		if (sessionIsland.getPrestige() == this.configurationPrestiges.getConfigurationSection("Island.Prestiges").getKeys(false).size())
		{
			player.sendMessage(this.prefix + "§7Vous avez déjà atteint le dernier prestige");
			return false;
		}
		
		int nextPrestige = sessionIsland.getPrestige() + 1;
		
		// si le joueur à l'or
		int money_required = this.configurationPrestiges.getInt("Island.Prestiges." + nextPrestige + ".required.money");
			
		if (!this.economy.has(player, money_required))
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas assez d'or, pour upgrade l'île");
			return false;
		}
		
		this.economy.withdrawPlayer(player, money_required);
		sessionIsland.setPrestige(nextPrestige);
		
		this.gain(sessionIsland, nextPrestige, player);
		
		
		// ----------------- REGISTER FILE SQL---------------------
		
		SQLQueryManagerIsland sqlQueryManagerIsland = new SQLQueryManagerIsland();
		sqlQueryManagerIsland.saveQueryIslandToFile(sessionIsland);
		
		new BorderIsland().setBorder(player, sessionIsland.getCenterLocation(), sessionIsland.getIslandSize().getBlockX());
		
		player.sendMessage(this.prefix + "§7Bravo vous avez gagner 1 prestige");
		return true;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		return List.of();
	}
	
	private void gain(SessionIsland sessionIsland, int nextPrestige, Player player)
	{
		ConfigurationSection gainSection = this.configurationPrestiges.getConfigurationSection("Island.Prestiges." + nextPrestige + ".gain");
		
		if (gainSection != null)
		{
			int newSize = gainSection.getInt("island_size", 0);
			sessionIsland.setIslandSize(newSize);
			
			List<String> commands = gainSection.getStringList("commandes");
			for (String command : commands)
			{
				if (!command.isBlank()) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", player.getName()));
			}
		}
	}
}
