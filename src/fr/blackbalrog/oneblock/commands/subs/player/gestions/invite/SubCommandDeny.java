package fr.blackbalrog.oneblock.commands.subs.player.gestions.invite;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.manager.InvitationManager;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class SubCommandDeny implements SubCommandPlayer
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private InvitationManager invitationManager = OneBlock.getInstance().getInvitationManager();
	
	@Override
	public String getName()
	{
		return "refuser";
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
		
		if (args.length == 1)
		{
			Player owner = Bukkit.getPlayer(args[0]);
			
			if (owner == null)
			{
				player.sendMessage(this.prefix + "§7Se joueur n'est pas en ligne");
				return false;
			}
			
			if (!this.invitationManager.isInvited(owner.getUniqueId(), player.getUniqueId()))
			{
				player.sendMessage(this.prefix + "§7Vous n'avez pas reçu d'invitation de se joueur");
				return false;
			}
			
			this.invitationManager.remove(owner.getUniqueId(), player.getUniqueId());
			
			player.sendMessage(this.prefix + "§7Invitation §crefuser");
			owner.sendMessage(this.prefix + "§b" + player.getName() + " §7a §crefuser §7vôtre invitation");
			
			return true;
		}
		return false;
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
