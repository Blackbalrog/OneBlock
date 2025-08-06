package fr.blackbalrog.oneblock.commands.subs.admin.technique;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.admin.SubCommandAdmin;
import fr.blackbalrog.oneblock.api.technique.MemoryDiagnostics;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SubCommandMemory implements SubCommandAdmin
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@Override
	public String getName()
	{
		return "memory";
	}
	
	@Override
	public boolean executeAdmin(CommandSender sender, String[] args)
	{
		
		if (!sender.hasPermission("oneblock.command.admin.memory"))
		{
			sender.sendMessage(this.prefix + "§7Vous n'avez pas la permission");
			return false;
		}
		
		MemoryDiagnostics.printDiagnostics().forEach(sender::sendMessage);
		
		return true;
	}
	
	@Override
	public List<String> tabCompleteAdmin(CommandSender sender, String[] args)
	{
		return List.of();
	}
}
