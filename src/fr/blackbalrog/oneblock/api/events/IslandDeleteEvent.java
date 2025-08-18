package fr.blackbalrog.oneblock.api.events;

import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class IslandDeleteEvent extends Event
{
	
	private static HandlerList HANDLERS = new HandlerList();
	
	private Player player;
	private SessionIsland sessionIsland;
	
	public IslandDeleteEvent(Player player, SessionIsland sessionIsland)
	{
		this.player = player;
		this.sessionIsland = sessionIsland;
	}
	
	public Player getPlayer()
	{
		return this.player;
	}
	
	public SessionIsland getSessionIsland()
	{
		return this.sessionIsland;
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
