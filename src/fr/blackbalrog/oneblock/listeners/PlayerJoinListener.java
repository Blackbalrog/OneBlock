package fr.blackbalrog.oneblock.listeners;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.island.border.BorderIsland;
import fr.blackbalrog.oneblock.world.spawn.SpawnLocation;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener
{
	
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	private DefaultConfiguration configurationPrestiges = OneBlock.getInstance().getIslandPrestiges();
	private IslandManager islandManager = new IslandManager();
	private DefaultConfiguration configuration = OneBlock.getInstance().getConfiguration();
	
	@EventHandler
	public void onJoin(PlayerJoinEvent event)
	{
		Player player = event.getPlayer();
		
		this.sessionManager.createSessionPlayer(player.getUniqueId());
		
		this.islandDatabase.getAllIslandIds().forEach(islandId -> this.islandMemberDatabase.getMembersForIsland(islandId).forEach(uuid -> {
		
			if (player.getUniqueId().equals(uuid))
			{
				SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
				sessionPlayer.setSessionIsland(this.islandDatabase.loadIsland(islandId));
				
				SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
				sessionIsland.setSessionIslandMember(this.islandMemberDatabase.loadMember(uuid, sessionIsland));
			}
		}));
		
		SessionIsland sessionIsland = this.islandManager.getIslandAt(player.getLocation());
		
		if (sessionIsland != null)
		{
			int size = sessionIsland.getPrestige() == 0
					? this.configuration.getInt("Island.default.size")
					: this.configurationPrestiges.getInt("Island.Prestiges." + sessionIsland.getPrestige() + ".gain.island_size");
			new BorderIsland().setBorder(player, sessionIsland.getCenterLocation(), size);
		}
		else
		{
			player.teleport(new SpawnLocation().getLocationSpawn(player));
		}
	}
}
