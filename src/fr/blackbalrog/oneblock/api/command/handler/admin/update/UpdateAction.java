package fr.blackbalrog.oneblock.api.command.handler.admin.update;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface UpdateAction
{
	String name();
	boolean execute(CommandSender sender, String[] args);
	List<String> tabComplete(CommandSender sender, String[] args);
}
