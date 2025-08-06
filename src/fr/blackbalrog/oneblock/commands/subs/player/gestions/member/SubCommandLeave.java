package fr.blackbalrog.oneblock.commands.subs.player.gestions.member;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.command.handler.player.SubCommandPlayer;
import fr.blackbalrog.oneblock.api.database.libs.IslandMemberDatabase;
import fr.blackbalrog.oneblock.api.database.manager.SQLQueryManagerMember;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.spawn.SpawnLocation;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class SubCommandLeave implements SubCommandPlayer
{
	
	private Console console = OneBlock.getInstance().getConsole();
	private String prefix = OneBlock.getInstance().getPrefix();
	private IslandMemberDatabase islandMemberDatabase = OneBlock.getInstance().getIslandMemberDatabase();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	@Override
	public String getName()
	{
		return "leave";
	}
	
	@Override
	public boolean executePlayer(CommandSender sender, String[] args)
	{
		if (!(sender instanceof Player))
		{
			this.console.setError("Seul un joueur peut exécuter cette commande");
			return false;
		}
		Player player = (Player) sender;
		UUID playerUuid = player.getUniqueId();
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(playerUuid);
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		
		if (sessionIsland == null)
		{
			player.sendMessage(this.prefix + "§7Vous n'avez pas d'île ici");
			return false;
		}
		
		SessionIslandMember islandMember = sessionIsland.getSessionIslandMember();
		
		if (islandMember.getRole(playerUuid) == Role.OWNER)
		{
			player.sendMessage(this.prefix + "§7Pour supprimer votre île, tapez §c/ob delete");
			return false;
		}
		
		// ----------------- REGISTER FILE SQL---------------------
		
		SQLQueryManagerMember sqlQueryManagerMember = new SQLQueryManagerMember();
		// Supprime toutes les actions dans le fichier concernant le joueur
		sqlQueryManagerMember.deleteActionSQLMemberFromFile(sessionIsland, playerUuid);
		
		this.islandMemberDatabase.deleteMember(sessionIsland.getIslandId(), playerUuid);
		sessionIsland.getSessionIslandMember().removeMember(playerUuid);
		
		player.teleport(new SpawnLocation().getLocationSpawn(player));
		player.sendMessage(this.prefix + "§7Vous avez quitté l'île");
		return true;
	}
	
	@Override
	public List<String> tabCompletePlayer(CommandSender sender, String[] args)
	{
		return List.of();
	}
}
