package fr.blackbalrog.oneblock.api.events;

import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class BreackBlockGeneratorEvent extends Event
{
	private static HandlerList HANDLERS = new HandlerList();
	private Player player;
	private SessionIsland sessionIsland;
	private Material material;
	
	public BreackBlockGeneratorEvent(Player player, SessionIsland sessionIsland, Material material)
	{
		this.player = player;
		this.sessionIsland = sessionIsland;
		this.material = material;
	}
	
	public Player getPlayer()
	{
		return this.player;
	}
	
	public SessionIsland getSessionIsland()
	{
		return this.sessionIsland;
	}
	
	public Material getMaterial()
	{
		return this.material;
	}
	
	public static HandlerList getHandlerList()
	{
		return HANDLERS;
	}
	
	@Override
	public HandlerList getHandlers()
	{
		return HANDLERS;
	}
}
