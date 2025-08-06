package fr.blackbalrog.oneblock.api.sessions;

import java.util.UUID;

public class SessionPlayer
{
	private UUID islandId;
	private SessionIsland sessionIsland;
	private boolean access = false;
	
	public void setIslandId(UUID islandId)
	{
		this.islandId = islandId;
	}
	
	public UUID getIslandId()
	{
		return this.islandId;
	}
	
	public void setSessionIsland(SessionIsland sessionIsland)
	{
		this.sessionIsland = sessionIsland;
	}
	
	public boolean hasIsland()
	{
		return this.sessionIsland != null;
	}
	
	public SessionIsland getSessionIsland()
	{
		return this.sessionIsland;
	}
	
	public void setAccess(boolean access)
	{
		this.access = access;
	}
	
	public boolean hasAccess()
	{
		return this.access;
	}
}
