package fr.blackbalrog.oneblock.api.listener.manager;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.manager.IslandManager;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.listener.permission.Permissions;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.OneBlockWorldManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Service unique pour toutes les vérifications de permissions sur une île
 */
public class ProtectionService
{
	private static SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	private static IslandManager islandManager = new IslandManager();
	
	/**
	 * Vérifie si le joueur a la permission de faire l'action donnée sur la position donnée
	 */
	public static boolean can(Player player, Location location, Permissions permission)
	{
		if (!location.getWorld().getName().equals(OneBlockWorldManager.WORLD_NAME)) return true;
		
		if (location == null) return false;
		
		SessionPlayer sessionPlayer = sessionManager.getSessionPlayer(player.getUniqueId());
		if (!sessionPlayer.hasIsland()) return false;
		
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		
		SessionIslandMember sessionIslandMember = sessionIsland.getSessionIslandMember();
		
		SessionIsland islandAt = islandManager.getIslandAt(player.getLocation());
		if (islandAt != sessionPlayer.getSessionIsland())
		{
			if (sessionPlayer.hasAccess())
			{
				if (location.equals(islandAt.getLocationBlockRegen())) return false;
				return true;
			}
			
			if (sessionIslandMember.getRole(player.getUniqueId()) == Role.TRUSTED)
			{
				/*
				Map<String, Boolean> perms = sessionIslandMember.getPermissionsAccess();
				player.sendMessage("Vous êtes membre");
				return perms.get(permission.name());
				 */
				return true;
			}
			return false;
		}
		else
		{
			if (sessionIslandMember.getMembers().contains(player.getUniqueId()))
			{
				if (sessionIslandMember.getRole(player.getUniqueId()) == Role.OWNER)
				{
					return true;
				}
				
				else if (sessionIslandMember.getRole(player.getUniqueId()) == Role.MEMBER)
				{
					return sessionIslandMember.hasPermissionAccess(player.getUniqueId(), permission);
				}
				
			}
			
		}
		return false;
	}
	
}
