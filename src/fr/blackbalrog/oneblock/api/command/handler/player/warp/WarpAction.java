package fr.blackbalrog.oneblock.api.command.handler.player.warp;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface WarpAction
{
	String name();
	boolean execute(CommandSender sender, String[] args);
	List<String> tabComplete(CommandSender sender, String[] args);
}
