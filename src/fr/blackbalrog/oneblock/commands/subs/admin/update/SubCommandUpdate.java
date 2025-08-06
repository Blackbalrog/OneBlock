package fr.blackbalrog.oneblock.commands.subs.admin.update;

import fr.blackbalrog.oneblock.api.command.handler.admin.SubCommandAdmin;
import fr.blackbalrog.oneblock.api.command.handler.admin.update.UpdateAction;
import fr.blackbalrog.oneblock.api.command.handler.admin.world.WorldAction;
import fr.blackbalrog.oneblock.commands.subs.admin.update.actions.LevelAction;
import fr.blackbalrog.oneblock.commands.subs.admin.update.actions.PrestigeAction;
import fr.blackbalrog.oneblock.commands.subs.admin.world.actions.CreateWorldAction;
import fr.blackbalrog.oneblock.commands.subs.admin.world.actions.DeleteWorldAction;
import org.bukkit.command.CommandSender;

import java.util.*;
import java.util.stream.Collectors;

public class SubCommandUpdate implements SubCommandAdmin
{
	
	private final Map<String, UpdateAction> actions = new HashMap<>();
	
	public SubCommandUpdate()
	{
		this.register(new PrestigeAction());
		this.register(new LevelAction());
	}
	
	@Override
	public String getName()
	{
		return "update";
	}
	
	@Override
	public boolean executeAdmin(CommandSender sender, String[] args)
	{
		if (args.length == 0)
		{
			sender.sendMessage("§cUsage : /oneblock admin update <" + String.join("|", this.actions.keySet()) + ">");
			return true;
		}
		
		String key = args[0].toLowerCase();
		UpdateAction action = this.actions.get(key);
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
	public List<String> tabCompleteAdmin(CommandSender sender, String[] args)
	{
		if (args.length == 1)
		{
			return this.actions.keySet().stream()
					.filter(a -> a.startsWith(args[0].toLowerCase()))
					.collect(Collectors.toList());
		}
		UpdateAction action = this.actions.get(args[0].toLowerCase());
		if (action != null)
		{
			String[] sub = Arrays.copyOfRange(args, 1, args.length);
			return action.tabComplete(sender, sub);
		}
		return Collections.emptyList();
	}
	
	private void register(UpdateAction action)
	{
		this.actions.put(action.name(), action);
	}
	
}
