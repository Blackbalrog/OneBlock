package fr.blackbalrog.oneblock.commands.subs.player;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.color.Hexadecimal;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SubCommandCredit implements SubCommandPlayer
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@Override
	public String getName()
	{
		return "credit";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		
		sender.sendMessage("§7§m-----------§r " + this.prefix + "§7§m-----------");
		sender.sendMessage("");
		sender.sendMessage(Hexadecimal.format("#276CAADévelopper par:"));
		String blackbalrog = Hexadecimal.setDegrader("Blackbalrog", "#C11007", "#44403B");
		String salems = Hexadecimal.setDegrader("Salem's", "#31C950", "#79716B");
		String anywere = Hexadecimal.setDegrader("Anywere", "#53EAFD", "#ED6AFF");
		sender.sendMessage(blackbalrog + " §7| " + salems + " §7| " + anywere);
		sender.sendMessage("");
		sender.sendMessage("§7Développer pour: ");
		sender.sendMessage(Hexadecimal.setDegrader("Oseria", "#FF8904", "#FFDF20"));
		sender.sendMessage("");
		sender.sendMessage("§7§m--------------------------------");
		return false;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		return List.of();
	}
}
