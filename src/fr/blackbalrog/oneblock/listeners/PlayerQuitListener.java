package fr.blackbalrog.oneblock.listeners;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener
{
	
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	
	@EventHandler
	public void onQuit(PlayerQuitEvent event)
	{
		Player player = event.getPlayer();
		SessionIsland sessionIsland = this.sessionManager.getSessionIslandId(player.getUniqueId());
		if (sessionIsland == null) return;
		
		if (sessionIsland != null && sessionIsland.getOwnerUuid() != null)
		{
			this.islandDatabase.sendFromFileToDatabase(sessionIsland.getIslandId().toString());
		}
		
		SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
		if (sessionIslandMember == null) return;
		
		if (sessionIslandMember != null && sessionIslandMember.getMembers().contains(player.getUniqueId()))
		{
			this.islandMemberDatabase.sendFromFileToDatabase(sessionIsland.getIslandId().toString());
		}
		
		this.sessionManager.removeSessionIslandId(player.getUniqueId());
		this.sessionManager.removeSessionPlayer(player.getUniqueId());
	}
	
}
