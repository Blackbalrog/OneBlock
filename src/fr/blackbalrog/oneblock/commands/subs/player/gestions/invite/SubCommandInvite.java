package fr.blackbalrog.oneblock.commands.subs.player.gestions.invite;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.manager.InvitationManager;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class SubCommandInvite implements SubCommandPlayer
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	private IslandManager islandManager = new IslandManager();
	private InvitationManager invitationManager = OneBlock.getInstance().getInvitationManager();
	private IslandMemberDatabase memDb = OneBlock.getInstance().getIslandMemberDatabase();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	@Override
	public String getName()
	{
		return "invite";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			sender.sendMessage(prefix + "§7Vous ne pouvez pas effectuer cette commande");
			return false;
		}
		
		Player player = (Player) sender;
		
		if (args.length != 1)
		{
			return false;
		}
		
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
			player.sendMessage(prefix + "§7Vous n'êtes pas le propriétaire de cette île");
			return false;
		}
		
		Player target = Bukkit.getPlayerExact(args[0]);
		if (target == null)
		{
			player.sendMessage(prefix + "§7Ce joueur n'est pas en ligne");
			return false;
		}
		
		UUID targetUuid = target.getUniqueId();
		
		if (sessionIslandMember.getMembers().contains(target.getUniqueId()))
		{
			player.sendMessage(prefix + "§b" + target.getName() + " §7fait déjà partie de votre île");
			return false;
		}
		
		AtomicBoolean hasIsland = new AtomicBoolean(false);
		
		this.sessionManager.getSessionIslandIdMap().values().forEach(island -> {
		
			SessionIslandMember sessionsMember = island.getSessionIslandMember();
			
			if (sessionsMember.getMembers().contains(targetUuid))
			{
				hasIsland.set(true);
			}
		
		});
		
		if (hasIsland.get())
		{
			player.sendMessage(prefix + "§7Ce joueur possède déjà une île");
			return false;
		}
		
		
		if (this.invitationManager.isInvited(player.getUniqueId(), targetUuid))
		{
			player.sendMessage(prefix + "§7Vous avez déjà envoyé une invitation à §b" + target.getName());
			return false;
		}
		
		this.invitationManager.invite(player.getUniqueId(), targetUuid);
		
		player.sendMessage(prefix + "§7Invitation envoyée à §b" + target.getName());
		target.sendMessage(prefix + "§7Vous avez reçu une invitation de §b" + player.getName() + " §7pour rejoindre son île");
		target.sendMessage("§7Taper §a/ob accepter " + player.getName());
		target.sendMessage("§7ou  §c/ob refuser " + player.getName());
		return true;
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
