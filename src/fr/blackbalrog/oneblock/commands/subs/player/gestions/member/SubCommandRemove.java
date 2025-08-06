package fr.blackbalrog.oneblock.commands.subs.player.gestions.member;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.database.manager.SQLQueryManagerMember;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

public class SubCommandRemove implements SubCommandPlayer
{
	
	private Console console = OneBlock.getInstance().getConsole();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private IslandManager islandManager = new IslandManager();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@Override
	public String getName()
	{
		return "remove";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			this.console.setError("Seul un joueur peut effectuer cette commande");
			return false;
		}
		Player player = (Player) sender;
		
		if (args.length != 1)
		{
			return false;
		}
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		
		if (sessionIsland == null)
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas d'île ici");
			return false;
		}
		
		SessionIslandMember islandMember = sessionIsland.getSessionIslandMember();
		
		if (islandMember.getRole(player.getUniqueId()) != Role.OWNER)
		{
			player.sendMessage(this.prefix + "§7Vous n'êtes pas le propriétaire de cette île");
			return false;
		}
		
		OfflinePlayer offlineTarget = Bukkit.getOfflinePlayer(args[0]);
		UUID targetUuid = offlineTarget.getUniqueId();
		
		SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
		
		if (!this.islandMemberDatabase.getMembersForIsland(sessionIsland.getIslandId()).contains(targetUuid))
		{
			player.sendMessage(this.prefix + "§7Ce joueur n'est pas membre de votre île");
			return false;
		}
		
		SessionPlayer sessionTarget = this.sessionManager.getSessionPlayer(targetUuid);
		if (sessionTarget != null) sessionTarget.setSessionIsland(null);
		
		
		// ----------------- REGISTER FILE SQL---------------------
		
		SQLQueryManagerMember sqlQueryManagerMember = new SQLQueryManagerMember();
		// Supprime toutes les actions dans le fichier concernant le joueur
		sqlQueryManagerMember.deleteActionSQLMemberFromFile(sessionIsland, targetUuid);
		
		
		sessionIslandMember.removeMember(targetUuid);
		
		player.sendMessage(this.prefix + "§7Vous avez retiré §b" + offlineTarget.getName() + " §7de votre île");
		if (offlineTarget.isOnline())
		{
			offlineTarget.getPlayer().sendMessage(this.prefix + "§7Vous avez été retiré de l'île de §b" + player.getName());
		}
		
		this.islandMemberDatabase.deleteMember(sessionIsland.getIslandId(), targetUuid);
		
		return true;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player) || args.length != 1)
		{
			return List.of();
		}
		
		Player player = (Player) sender;
		SessionIsland island = this.islandManager.getIslandAt(player.getLocation());
		if (island == null)
		{
			return List.of();
		}
		
		String partial = args[0].toLowerCase(Locale.ROOT);
		return this.islandMemberDatabase.getMembersForIsland(island.getIslandId()).stream()
				.map(Bukkit::getOfflinePlayer)
				.map(OfflinePlayer::getName)
				.filter(name -> name != null && name.toLowerCase(Locale.ROOT).startsWith(partial))
				.collect(Collectors.toList());
	}
}
