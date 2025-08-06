package fr.blackbalrog.oneblock.commands.subs.admin.items;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.builder.items.OneBlockItems;
import fr.blackbalrog.oneblock.api.command.handler.admin.SubCommandAdmin;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class SubCommandGiveItem implements SubCommandAdmin
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@Override
	public String getName()
	{
		return "give";
	}
	
	@Override
	public boolean executeAdmin(CommandSender sender, String[] args)
	{
		
		if (!sender.hasPermission("oneblock.command.admin.give.*"))
		{
			sender.sendMessage(this.prefix + "§7Vous navez pas la permission");
			return false;
		}
		
		if (args.length == 2)
		{
			Player target = Bukkit.getPlayer(args[0]);
			if (target == null)
			{
				sender.sendMessage(this.prefix + "§7Le joueur n'est pas connecter");
				return false;
			}
			
			if (args[1].equalsIgnoreCase("item-block-regen"))
			{
				target.getInventory().addItem(new OneBlockItems().itemBlockRegen());
				target.sendMessage(this.prefix + "§7Vous avez reçu x1 item Block de regénération");
				return true;
			}
			
		}
		
		return false;
	}
	
	@Override
	public List<String> tabCompleteAdmin(CommandSender sender, String[] args)
	{
		if (args.length == 1)
		{
			return Bukkit.getOnlinePlayers().stream()
					.map(Player::getName)
					.toList();
		}
		
		if (args.length == 2)
		{
			return List.of("item-block-regen");
		}
		return List.of("");
	}
}
