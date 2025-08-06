package fr.blackbalrog.oneblock.commands.subs.player.gestions.warps;

import fr.blackbalrog.oneblock.api.command.handler.admin.SubCommandAdmin;
import fr.blackbalrog.oneblock.api.command.handler.admin.update.UpdateAction;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.command.handler.player.warp.WarpAction;
import fr.blackbalrog.oneblock.commands.subs.admin.update.actions.LevelAction;
import fr.blackbalrog.oneblock.commands.subs.admin.update.actions.PrestigeAction;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.warps.actions.SubCommandCreateWarp;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.warps.actions.SubCommandDeleteWarp;
import org.bukkit.command.CommandSender;

import java.util.*;
import java.util.stream.Collectors;

public class SubCommandWarp implements SubCommandPlayer
{
	
	private final Map<String, WarpAction> actions = new HashMap<>();
	
	public SubCommandWarp()
	{
		this.register(new SubCommandCreateWarp());
		this.register(new SubCommandDeleteWarp());
	}
	
	@Override
	public String getName()
	{
		return "warp";
	}

	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (args.length == 0)
		{
			sender.sendMessage("§cUsage : /oneblock warp <" + String.join("|", this.actions.keySet()) + ">");
			return true;
		}
		
		String key = args[0].toLowerCase();
		WarpAction action = this.actions.get(key);
		if (action == null)
		{
			sender.sendMessage("§cAction inconnue: " + key);
			return true;
		}
		
		// délègue tout le reste
		String[] sub = Arrays.copyOfRange(args, 1, args.length);
		return action.execute(sender, sub);
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		if (args.length == 1)
		{
			return this.actions.keySet().stream()
					.filter(a -> a.startsWith(args[0].toLowerCase()))
					.collect(Collectors.toList());
		}
		WarpAction action = this.actions.get(args[0].toLowerCase());
		if (action != null)
		{
			String[] sub = Arrays.copyOfRange(args, 1, args.length);
			return action.tabComplete(sender, sub);
		}
		return Collections.emptyList();
	}
	
	private void register(WarpAction action)
	{
		this.actions.put(action.name(), action);
	}
	
}
