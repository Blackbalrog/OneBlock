package fr.blackbalrog.oneblock.commands.subs.player.gestions.invite;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.manager.InvitationManager;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.island.border.BorderIsland;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.List;

public class SubCommandAccept implements SubCommandPlayer
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private InvitationManager invitationManager = OneBlock.getInstance().getInvitationManager();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	
	@Override
	public String getName()
	{
		return "accepter";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			sender.sendMessage(this.prefix + "§7Vous ne pouvez pas effectuer cette commande");
			return false;
		}
		
		Player player = (Player) sender;
		
		if (args.length != 1)
		{
			return false;
		}
		
		Player owner = Bukkit.getPlayerExact(args[0]);
		if (owner == null)
		{
			player.sendMessage(this.prefix + "§7Ce joueur n'est pas en ligne");
			return false;
		}
		
		UUID ownerUuid  = owner.getUniqueId();
		UUID memberUuid = player.getUniqueId();
		
		if (!this.invitationManager.isInvited(ownerUuid, memberUuid))
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas reçu d'invitation de ce joueur");
			return false;
		}
		
		SessionPlayer sessionMember = this.sessionManager.getSessionPlayer(memberUuid);
		
		if (sessionMember.hasIsland())
		{
			player.sendMessage(this.prefix + "§7Vous avez déjà une île ou êtes membre dans une île");
			player.sendMessage("§7Si vous êtes le proprietaire d'une île, veuillez la quitter: /oneblock delete");
			player.sendMessage("§7Si vous êtes membre d'une île, veuillez la quitter: /oneblock leave");
			return false;
		}
		
		SessionPlayer sessionOwner = this.sessionManager.getSessionPlayer(ownerUuid);
		
		if (!sessionOwner.hasIsland())
		{
			player.sendMessage(this.prefix + "§7Se joueur n'a plus d'île");
			return false;
		}
		
		SessionIsland sessionIsland = sessionOwner.getSessionIsland();
		
		SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
		sessionIslandMember.addMember(memberUuid);
		sessionIslandMember.setRole(memberUuid, Role.MEMBER);
		
		sessionIslandMember.setPermissionAccess(memberUuid, Permissions.BLOCK_BREAK, true);
		sessionIslandMember.setPermissionAccess(memberUuid, Permissions.BLOCK_PLACE, true);
		//sessionIslandMember.setPermissionAccess(memberUuid, Permissions.INTERACT, true);
		
		this.islandMemberDatabase.upsertMember(sessionIsland.getIslandId(), sessionIslandMember, memberUuid);
		
		sessionMember.setSessionIsland(sessionOwner.getSessionIsland());
		
		this.invitationManager.remove(ownerUuid, memberUuid);
		player.sendMessage(prefix + "§7Invitation §aacceptée");
		owner.sendMessage(prefix + "§b" + player.getName() + " §7a §aaccepté §7votre invitation");
		
		new BorderIsland().setBorder(player, sessionIsland.getCenterLocation(), sessionIsland.getIslandSize().getBlockX());
		
		player.teleport(sessionIsland.getHomeLocation());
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
