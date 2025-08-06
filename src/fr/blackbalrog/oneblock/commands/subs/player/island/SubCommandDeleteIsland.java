package fr.blackbalrog.oneblock.commands.subs.player.island;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.database.manager.SQLQueryManagerIsland;
import fr.blackbalrog.oneblock.api.database.manager.SQLQueryManagerMember;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.spawn.SpawnLocation;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SubCommandDeleteIsland implements SubCommandPlayer
{
	
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	private Console console = OneBlock.getInstance().getConsole();
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@Override
	public String getName()
	{
		return "delete";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			this.console.setError(ConsoleMessage.isNotPlayer());
			return false;
		}
		
		Player player = (Player) sender;
		UUID playerId = player.getUniqueId();
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(playerId);
		
		if (!sessionPlayer.hasIsland())
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas d'île");
			return false;
		}
		
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		
		SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
		sessionIslandMember.getRole(playerId);
		
		if (sessionIslandMember.getRole(playerId) != Role.OWNER)
		{
			player.sendMessage(this.prefix + "§7Vous n'êtes pas le propriétaire de l'île");
			return false;
		}
		
		World world = sessionIsland.getCenterLocation().getWorld();
		if (world == null)
		{
			player.sendMessage(this.prefix + "§7Le monde OneBlock n'existe pas");
			return false;
		}
		
		int size = sessionIsland.getIslandSize().getBlockX();
		Location center = sessionIsland.getCenterLocation();
		this.deleteIslandArea(center, size);
		
		UUID islandId = sessionIsland.getIslandId();
		
		this.sessionManager.removeSessionIslandId(islandId);
		
		this.islandDatabase.deleteIsland(islandId);
		this.islandMemberDatabase.deleteMembersOfIsland(islandId);
		
		// ----------------- REGISTER FILE SQL---------------------
		
		// Supprimer les actions dans les fichiers
		SQLQueryManagerIsland sqlQueryManagerIsland = new SQLQueryManagerIsland();
		SQLQueryManagerMember sqlQueryManagerMember = new SQLQueryManagerMember();
		
		sqlQueryManagerIsland.deleteActionSQLIslandFromFile(sessionIsland);
		sqlQueryManagerMember.deleteActionSQLMemberFromFile(sessionIsland, playerId);
		
		
		Bukkit.getScheduler().runTaskLater(OneBlock.getInstance(), () -> {
			sessionPlayer.setSessionIsland(null);
		}, 1L);
		
		player.sendMessage(this.prefix + "§7Île supprimée");
		player.teleport(new SpawnLocation().getLocationSpawn(player));
		return true;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		return List.of();
	}
	
	public void deleteIslandArea(Location center, int radius)
	{
		List<Block> blocks = new ArrayList<>();
		
		for (int x = - radius; x <= radius; x++)
		{
			for (int y = 0; y < center.getWorld().getMaxHeight(); y++)
			{
				for (int z = - radius; z <= radius; z++)
				{
					Location location = center.clone().add(x, y, z);
					blocks.add(location.getBlock());
				}
			}
		}
		
		new BukkitRunnable()
		{
			int index = 0;
			final int batchSize = 1000;
			
			@Override
			public void run()
			{
				int count = 0;
				while (index < blocks.size() && count < batchSize)
				{
					Block block = blocks.get(index++);
					block.setType(Material.AIR, false);
					count++;
				}
				if (index >= blocks.size())
				{
					this.cancel();
				}
			}
		}.runTaskTimer(OneBlock.getInstance(), 0L, 1L);
	}
}