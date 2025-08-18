package fr.blackbalrog.oneblock;

import fr.blackbalrog.oneblock.api.command.handler.CommandOneBlock;
import fr.blackbalrog.oneblock.api.configurations.ConfigurationManager;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.connection.Database;
import fr.blackbalrog.oneblock.api.database.libs.IslandDatabase;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.database.libs.IslandWarpDatabase;
import fr.blackbalrog.oneblock.api.manager.DeleteIslandManager;
import fr.blackbalrog.oneblock.api.manager.InvitationManager;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.commands.subs.admin.configuration.SubCommandReload;
import fr.blackbalrog.oneblock.commands.subs.admin.island.SubCommandIslandAccess;
import fr.blackbalrog.oneblock.commands.subs.admin.items.SubCommandGiveItem;
import fr.blackbalrog.oneblock.commands.subs.admin.spawn.SubCommandSetSpawn;
import fr.blackbalrog.oneblock.commands.subs.admin.technique.SubCommandMemory;
import fr.blackbalrog.oneblock.commands.subs.admin.update.SubCommandUpdate;
import fr.blackbalrog.oneblock.commands.subs.admin.world.SubCommandWorld;
import fr.blackbalrog.oneblock.commands.subs.player.SubCommandCredit;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.invite.SubCommandAccept;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.invite.SubCommandDeny;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.invite.SubCommandInvite;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.member.SubCommandLeave;
import fr.blackbalrog.oneblock.commands.subs.player.gestions.member.SubCommandRemove;
import fr.blackbalrog.oneblock.commands.subs.player.island.*;
import fr.blackbalrog.oneblock.commands.subs.player.SubCommandSpawn;
import fr.blackbalrog.oneblock.listeners.*;
import fr.blackbalrog.oneblock.listeners.admin.TeleportBorderListener;
import fr.blackbalrog.oneblock.listeners.blocks.RegenBlockListener;
import fr.blackbalrog.oneblock.listeners.island.level.LevelListener;
import fr.blackbalrog.oneblock.listeners.island.protections.entity.ProtectionExplosionListener;
import fr.blackbalrog.oneblock.listeners.island.protections.patchs.PistonProtectionListener;
import fr.blackbalrog.oneblock.listeners.island.protections.player.ProtectionBlockBreakListener;
import fr.blackbalrog.oneblock.listeners.island.protections.player.ProtectionBlockPlaceListener;
import fr.blackbalrog.oneblock.listeners.items.InteractItemChangeLocationBlockRegenListener;
import fr.blackbalrog.oneblock.world.generator.AsyncOneBlockWorld;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class OneBlock extends JavaPlugin
{
	
	private static OneBlock instance;
	
	private ConfigurationManager configurationManager;
	private DefaultConfiguration configuration;
	private DefaultConfiguration islandPrestiges;
	private DefaultConfiguration islandLevel;
	private String prefix;
	private Console console;
	private Database database;
	private IslandDatabase islandDatabase;
	private IslandMemberDatabase islandMemberDatabase;
	private SessionManager sessionManager;
	private InvitationManager invitationManager;
	private static Economy economie = null;
	private IslandWarpDatabase islandWarpDatabase;
	private DeleteIslandManager deleteIslandManager;
	
	@Override
	public void onEnable()
	{
		instance = this;
		
		this.configurationManager = new ConfigurationManager();
		this.configurationManager.add(this.configuration = new DefaultConfiguration(this, "Configuration.yml"));
		this.configurationManager.add(this.islandPrestiges = new DefaultConfiguration(this, "IslandPrestiges.yml"));
		this.configurationManager.add(this.islandLevel = new DefaultConfiguration(this, "IslandLevel.yml"));
		
		this.prefix = this.configuration.getString("Prefix").replace('&', '§');
		this.console = new Console(this.prefix);
		
		if (!this.setupEconomy())
		{
			this.console.setError("Vault avec un plugin économie est requis !");
			this.getServer().getPluginManager().disablePlugin(this);
			return;
		}
		
		//this.initializeWorld();
		this.initializeDatabase();
		this.loadAndExecuteSQLFromFolder(this.getDataFolder().toPath().resolve("Data_Islands"));
		this.loadAndExecuteSQLFromFolder(this.getDataFolder().toPath().resolve("Data_Island_Members"));
		this.initializeSessions();
		
		this.invitationManager = new InvitationManager();
		this.deleteIslandManager = new DeleteIslandManager();
		// Si le serveur crash ajouter un fichier pour sauvegarder la localisation du centre afin de continuer la suppression
		for (String key : this.deleteIslandManager.getConfiguration().getKeys(false))
		{
			ConfigurationSection section = this.deleteIslandManager.getConfiguration().getConfigurationSection(key);
			
			World world = Bukkit.getWorld(section.getString("world"));
			if (world == null) continue;
			
			int x = section.getInt("x");
			int z = section.getInt("z");
			
			Location center = new Location(world, x, Integer.MAX_VALUE, z);
			
			new IslandManager().deleteIslandArea(center, section.getInt("radius"));
		}
		
		this.registerCommands();
		this.registerListeners();
		
		this.console.setEnable("Allumer");
		
		this.database.startKeepAlive();
	}
	
	@Override
	public void onDisable()
	{
		if (this.database != null)
		{
			this.database.disconnect();
		}
		else
		{
			this.console.setError("La connexion à la base de données n'a pas été initialisée");
		}
		
		this.sessionManager.clearAllSessions();
		
		this.console.setDisable("Eteint");
	}
	
	private boolean setupEconomy()
	{
		if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
		
		RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
		if (rsp == null) return false;
		
		economie = rsp.getProvider();
		return economie != null;
	}
	
	private void initializeWorld()
	{
		new AsyncOneBlockWorld().initWorld(Bukkit.getConsoleSender());
	}
	
	private void initializeDatabase()
	{
		this.database = new Database();
		this.database.connect();
		
		this.sessionManager = new SessionManager();
		this.islandDatabase = new IslandDatabase();
		this.islandMemberDatabase = new IslandMemberDatabase();
		
		this.islandDatabase.createTable();
		this.islandMemberDatabase.createTableMember();
		
		this.islandWarpDatabase = new IslandWarpDatabase();
		this.islandWarpDatabase.createTableWarps();
		
		if (this.database.isDisconnected())
		{
			this.console.setError("Connexion à la base de données échouée");
		}
	}
	
	
	private void initializeSessions()
	{
		for (Player player : Bukkit.getOnlinePlayers())
		{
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
		}
	}
	
	private void loadAndExecuteSQLFromFolder(Path folderPath)
	{
		try
		{
			// Vérifier si le dossier existe, sinon le créer
			if (!Files.exists(folderPath))
			{
				Files.createDirectories(folderPath);
				this.console.setDebug("Dossier créé: " + folderPath);
			}
			
			// Parcourir tous les fichiers dans le dossier
			Files.walk(folderPath).filter(Files::isRegularFile).parallel().forEach(file -> {
				try
				{
					// Lire le contenu des fichiers SQL
					List<String> queries = Files.readAllLines(file, StandardCharsets.UTF_8);
					
					// Se connecter à la base de données et exécuter les requêtes
					try (Connection connection = this.database.getConnection())
					{
						for (String query : queries)
						{
							try (PreparedStatement preparedStatement = connection.prepareStatement(query))
							{
								preparedStatement.executeUpdate();
							}
						}
						this.console.setDebug("Requêtes SQL exécutées depuis le fichier: " + file);
						
						// Supprimer le fichier après exécution des requêtes
						Files.delete(file);
						this.console.setDebug("Fichier supprimé: " + file);
					}
				}
				catch (IOException | SQLException exception)
				{
					exception.printStackTrace();
				}
			});
		}
		catch (IOException exception)
		{
			exception.printStackTrace();
		}
	}
	
	
	
	private void registerCommands()
	{
		CommandOneBlock handler = new CommandOneBlock();
		
		// PLAYER
		handler.registerPlayer(new SubCommandCreateIsland());
		handler.registerPlayer(new SubCommandDeleteIsland());
		handler.registerPlayer(new SubCommandHomeIsland());
		handler.registerPlayer(new SubCommandSpawn());
		handler.registerPlayer(new SubCommandInfoIsland());
		handler.registerPlayer(new SubCommandInvite());
		handler.registerPlayer(new SubCommandAccept());
		handler.registerPlayer(new SubCommandDeny());
		handler.registerPlayer(new SubCommandRemove());
		handler.registerPlayer(new SubCommandLeave());
		handler.registerPlayer(new SubCommandPrestiges());
		handler.registerPlayer(new SubCommandCredit());
		
		// ADMIN
		handler.registerAdmin(new SubCommandWorld());
		handler.registerAdmin(new SubCommandUpdate());
		handler.registerAdmin(new SubCommandSetSpawn());
		handler.registerAdmin(new SubCommandReload());
		handler.registerAdmin(new SubCommandIslandAccess());
		handler.registerAdmin(new SubCommandGiveItem());
		handler.registerAdmin(new SubCommandMemory());
		
		this.getCommand("oneblock").setExecutor(handler);
		this.getCommand("oneblock").setTabCompleter(handler);
	}
	
	private void registerListeners()
	{
		var pluginManager = Bukkit.getPluginManager();
		
		// SESSIONS ISLANDS, PLAYERS
		pluginManager.registerEvents(new PlayerJoinListener(), this);
		pluginManager.registerEvents(new PlayerQuitListener(), this);
		
		// ISLANDS
		pluginManager.registerEvents(new RegenBlockListener(), this);
		pluginManager.registerEvents(new PistonProtectionListener(), this);
		pluginManager.registerEvents(new InteractItemChangeLocationBlockRegenListener(), this);
		
		// UPGRADE
		pluginManager.registerEvents(new LevelListener(), this);
		
		// PROTECTIONS ISLANDS
		pluginManager.registerEvents(new ProtectionExplosionListener(), this);
		pluginManager.registerEvents(new ProtectionBlockBreakListener(), this);
		pluginManager.registerEvents(new ProtectionBlockPlaceListener(), this);
		//pluginManager.registerEvents(new ProtectionInteractListener(), this);
		
		// ISLANDS ADMIN
		pluginManager.registerEvents(new TeleportBorderListener(), this);
	}
	
	public static OneBlock getInstance()
	{
		return instance;
	}
	
	public ConfigurationManager getConfigurationManager()
	{
		return this.configurationManager;
	}
	
	public DefaultConfiguration getConfiguration()
	{
		return this.configuration;
	}
	
	public DefaultConfiguration getIslandPrestiges()
	{
		return this.islandPrestiges;
	}
	
	public DefaultConfiguration getIslandLevel()
	{
		return this.islandLevel;
	}
	
	public String getPrefix()
	{
		return this.prefix;
	}
	
	public Console getConsole()
	{
		return this.console;
	}
	
	public Database getDatabase()
	{
		return this.database;
	}
	
	public IslandDatabase getIslandDatabase()
	{
		return this.islandDatabase;
	}
	
	public IslandMemberDatabase getIslandMemberDatabase()
	{
		return this.islandMemberDatabase;
	}
	
	public SessionManager getSessionManager()
	{
		return this.sessionManager;
	}
	
	public InvitationManager getInvitationManager()
	{
		return this.invitationManager;
	}
	
	public DeleteIslandManager getDeleteIslandManager()
	{
		return this.deleteIslandManager;
	}
	
	public static Economy getEconomy()
	{
		return economie;
	}
}