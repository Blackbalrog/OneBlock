package fr.blackbalrog.oneblock.api.sessions;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.message.Console;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SessionManager
{
	private Map<UUID, SessionPlayer> sessionPlayerMap;
	private Map<UUID, SessionIsland> sessionIslandMap;
	private Console console = OneBlock.getInstance().getConsole();
	
	public SessionManager()
	{
		this.sessionPlayerMap = new HashMap<>();
		this.sessionIslandMap = new HashMap<>();
	}
	
	public void createSessionPlayer(UUID playerUUID)
	{
		if (!this.sessionPlayerMap.containsKey(playerUUID)) this.sessionPlayerMap.put(playerUUID, new SessionPlayer());
	}
	
	public void removeSessionPlayer(UUID playerUUID)
	{
		this.sessionPlayerMap.remove(playerUUID);
	}
	
	public SessionPlayer getSessionPlayer(UUID playerUUID)
	{
		return this.sessionPlayerMap.get(playerUUID);
	}
	
	public Map<UUID, SessionPlayer> getSessionPlayerMap()
	{
		return this.sessionPlayerMap;
	}
	
	public void createSessionIslandId(UUID id)
	{
		if (!this.sessionIslandMap.containsKey(id))
		{
			this.sessionIslandMap.put(id, new SessionIsland());
		}
	}
	
	public void removeSessionIslandId(UUID id)
	{
		this.sessionIslandMap.remove(id);
	}
	
	public SessionIsland getSessionIslandId(UUID id)
	{
		return this.sessionIslandMap.get(id);
	}
	
	public Map<UUID, SessionIsland> getSessionIslandIdMap()
	{
		return this.sessionIslandMap;
	}
	
	public void clearAllSessions()
	{
		if (this.sessionPlayerMap != null)
		{
			this.sessionPlayerMap.clear();
			this.console.setDebug("Sessions des joueurs supprimées");
		}
		
		if (this.sessionIslandMap != null)
		{
			this.sessionIslandMap.clear();
			this.console.setDebug("Sessions des îles supprimées");
		}
	}
	
	
}
