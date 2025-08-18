package fr.blackbalrog.oneblock.commands.subs.player.island;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.events.BreackBlockGeneratorEvent;
import fr.blackbalrog.oneblock.api.events.IslandCreateEvent;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.message.ConsoleMessage;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.island.border.BorderIsland;
import fr.blackbalrog.oneblock.world.island.utils.GridPos;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class SubCommandCreateIsland implements SubCommandPlayer
{
	
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private IslandDatabase islandDatabase = OneBlock.getInstance().getIslandDatabase();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	private DefaultConfiguration configuration = OneBlock.getInstance().getConfiguration();
	private Console console = OneBlock.getInstance().getConsole();
	private String prefix = OneBlock.getInstance().getPrefix();
	
	@Override
	public String getName()
	{
		return "create";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			this.console.setError(ConsoleMessage.isNotPlayer());
			return false;
		}
		
		Player player = (Player)sender;
		UUID playerId = player.getUniqueId();
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(playerId);
		
		if (sessionPlayer.hasIsland())
		{
			SessionIsland island = sessionPlayer.getSessionIsland();
			SessionIslandMember islandMember = island.getSessionIslandMember();
			
			if (islandMember.getRole(playerId) == Role.OWNER)
			{
				player.sendMessage(this.prefix + "§7Vous avez déjà une île");
				player.sendMessage("§7Si vous souhaitez la quitter pour créé une nouvelle île: /oneblock delete");
				return false;
			}
			else if (islandMember.getRole(playerId) == Role.MEMBER)
			{
				player.sendMessage(this.prefix + "§7Vous êtes membre d'une île");
				player.sendMessage("§7Si vous souhaitez la quitter pour créé vôtre île: /oneblock leave");
				return false;
			}
		}
		
		// Paramètres de création
		int level = 0;
		int size  = this.configuration.getInt("Island.default.size");
		World world = Bukkit.getWorld("OneBlock");
		if (world == null)
		{
			player.sendMessage(this.prefix + "§7Le monde OneBlock n'existe pas");
			return false;
		}
		
		// Détermine le centre disponible
		Location center = this.findNextIslandCenter(world);
		
		// Génère un islandId unique
		UUID islandId = player.getUniqueId();
		
		// Crée la session île
		this.sessionManager.createSessionIslandId(islandId);
		SessionIsland sessionIsland = this.sessionManager.getSessionIslandId(islandId);
		
		IslandCreateEvent islandCreateEvent = new IslandCreateEvent(player, sessionIsland);
		Bukkit.getServer().getPluginManager().callEvent(islandCreateEvent);
		
		sessionIsland.setIslandId(islandId);
		sessionIsland.setOwner(playerId);
		sessionIsland.setIslandName(player.getName());
		sessionIsland.setLevel(level);
		sessionIsland.setPrestige(0);
		sessionIsland.setCountBreakBlockGenerator(0);
		sessionIsland.setIslandSize(size);
		sessionIsland.setCenterLocation(
				center.getWorld(),
				center.getX(), center.getY(), center.getZ(),
				center.getYaw(), center.getPitch()
		);
		sessionIsland.setHomeLocation(sessionIsland.getCenterLocation());
		Location regenLoc = new Location(world, center.getBlockX(), center.getBlockY() - 1, center.getBlockZ());
		world.getBlockAt(regenLoc).setType(Material.OAK_WOOD);
		sessionIsland.setLocationBlockRegen(regenLoc);
		
		//SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(playerId);
		sessionPlayer.setSessionIsland(sessionIsland);
		
		// Persiste l'île
		this.islandDatabase.upsertIsland(sessionIsland);
		
		// Crée le membre OWNER avec permissions complètes
		SessionIslandMember sessionIslandMember = new SessionIslandMember();
		sessionIslandMember.addMember(playerId);
		sessionIslandMember.setRole(playerId, Role.OWNER);
		
		sessionIslandMember.setPermissionAccess(playerId, Permissions.BLOCK_BREAK, true);
		sessionIslandMember.setPermissionAccess(playerId, Permissions.BLOCK_PLACE, true);
		//sessionIslandMember.setPermissionAccess(playerId, Permissions.INTERACT, true);
		
		sessionIsland.setSessionIslandMember(sessionIslandMember);
		
		this.islandMemberDatabase.upsertMember(islandId, sessionIsland.getSessionIslandMember(), playerId);
		
		// Téléportation & bordure
		player.teleport(sessionIsland.getHomeLocation());
		new BorderIsland().setBorder(player, center, size);
		player.teleport(center);
		
		// Message de confirmation
		player.sendMessage("§8§m----------§r " + this.prefix + "§m----------");
		player.sendMessage("");
		player.sendMessage("§7§nInformations:");
		player.sendMessage("");
		player.sendMessage("§7Nom de l'île:§n   §r" + sessionIsland.getIslandName());
		player.sendMessage("");
		player.sendMessage("§7Niveau(x):§n      §b" + level);
		player.sendMessage("§7Taille:§n           §b" + size + "x" + size);
		player.sendMessage("");
		player.sendMessage("§7Île créée");
		player.sendMessage("");
		
		return true;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		return List.of();
	}
	
	private Location findNextIslandCenter(World world)
	{
		double spacing = 2000;
		
		List<UUID> islandIds = islandDatabase.getAllIslandIds();
		
		Set<GridPos> usedFromDb = islandIds.stream()
				.map(id -> islandDatabase.getCenterLocation(id))
				.filter(Objects::nonNull)
				.map(loc -> new GridPos(
						(int) Math.round(loc.getX()/spacing),
						(int) Math.round(loc.getZ()/spacing)
				))
				.collect(Collectors.toSet());
		
		Set<GridPos> usedFromSession = sessionManager
				.getSessionIslandIdMap()
				.values().stream()
				.map(SessionIsland::getCenterLocation)
				.filter(Objects::nonNull)
				.map(loc -> new GridPos(
						(int) Math.round(loc.getX()/spacing),
						(int) Math.round(loc.getZ()/spacing)
				))
				.collect(Collectors.toSet());
		
		Set<GridPos> usedFromDeletion = OneBlock.getInstance().getDeleteIslandManager().getMapDelete().entrySet().stream()
				.filter(e -> e.getValue().get())
				.map(Map.Entry::getKey)
				.map(loc -> new GridPos(
						(int) Math.round(loc.getX() / spacing),
						(int) Math.round(loc.getZ() / spacing)))
				.collect(Collectors.toSet());
		
		Set<GridPos> used = new HashSet<>(usedFromDb);
		used.addAll(usedFromSession);
		used.addAll(usedFromDeletion);
		
		Deque<GridPos> queue = new ArrayDeque<>();
		Set<GridPos> visited = new HashSet<>();
		GridPos origin = new GridPos(0, 0);
		
		queue.add(origin);
		visited.add(origin);
		
		int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
		while (!queue.isEmpty())
		{
			GridPos cur = queue.poll();
			if (!used.contains(cur))
			{
				return new Location(
						world,
						cur.x * spacing,
						100,
						cur.z * spacing
						);
			}
			for (int[] d : dirs)
			{
				GridPos next = new GridPos(cur.x + d[0], cur.z + d[1]);
				if (visited.add(next)) queue.add(next);
			}
			
		}
		return new Location(world, 0,100,0);
	}

}
