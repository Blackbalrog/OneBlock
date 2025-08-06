package fr.blackbalrog.oneblock.commands.subs.player.gestions.warps.actions;

import fr.blackbalrog.oneblock.api.command.handler.player.warp.WarpAction;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SubCommandDeleteWarp implements WarpAction
{
	
	@Override
	public String name()
	{
		return "delete";
	}
	
	@Override
	public boolean execute(CommandSender sender, String[] args)
	{
		return false;
	}
	
	@Override
	public List<String> tabComplete(CommandSender sender, String[] args)
	{
		return List.of();
	}
}