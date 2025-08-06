package fr.blackbalrog.oneblock.api.sessions;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

import java.util.*;

public class SessionIsland
{
	private UUID id;
	private UUID ownerUuid;
	private String islandName;
	private Location locationCenter;
	private Location homeLocation;
	private Location locationBlockRegen;
	private Vector islandSize;
	private int prestige = 0;
	private int level = 0;
	private int countBreakBlockGenerator = 0;
	
	private SessionIslandMember sessionIslandMember;
	private SessionWarps sessionWarps;
	
	public void setIslandId(UUID id)
	{
		this.id = id;
	}
	
	public UUID getIslandId()
	{
		return this.id;
	}
	
	public void setOwner(UUID ownerUuid)
	{
		this.ownerUuid = ownerUuid;
	}
	
	public UUID getOwnerUuid()
	{
		return this.ownerUuid;
	}
	
	public void setIslandName(String islandName)
	{
		this.islandName = islandName;
	}
	
	public String getIslandName()
	{
		return this.islandName;
	}
	
	public void setCenterLocation(World world, double x, double y, double z, float yaw, float pitch)
	{
		this.locationCenter = new Location(world, x, y, z, yaw, pitch);
	}
	
	public Location getCenterLocation()
	{
		return this.locationCenter;
	}
	
	public void setLocationBlockRegen(Location loc)
	{
		this.locationBlockRegen = loc;
	}
	
	public Location getLocationBlockRegen()
	{
		return this.locationBlockRegen;
	}
	
	public void setLevel(int level)
	{
		this.level = level;
	}
	
	public int getLevel()
	{
		return this.level;
	}
	
	public void setIslandSize(int size)
	{
		this.islandSize = new Vector(size*2, 0, size*2);
	}
	
	public Vector getIslandSize()
	{
		return this.islandSize;
	}
	
	public void setHomeLocation(Location homeLocation)
	{
		this.homeLocation = homeLocation;
	}
	
	public Location getHomeLocation()
	{
		return this.homeLocation;
	}
	
	public void setPrestige(int prestige)
	{
		this.prestige = prestige;
	}
	
	public int getPrestige()
	{
		return this.prestige;
	}
	
	public void setCountBreakBlockGenerator(int countBreakBlockGenerator)
	{
		this.countBreakBlockGenerator = countBreakBlockGenerator;
	}
	
	public int getCountBreakBlockGenerator()
	{
		return this.countBreakBlockGenerator;
	}
	
	public void setSessionIslandMember(SessionIslandMember sessionIslandMember)
	{
		this.sessionIslandMember = sessionIslandMember;
	}
	
	public SessionIslandMember getSessionIslandMember()
	{
		if (this.sessionIslandMember == null)
		{
			return new SessionIslandMember();
		}
		return this.sessionIslandMember;
	}

	public void setSessionWarps(SessionWarps sessionWarps)
	{
		this.sessionWarps = sessionWarps;
	}
	
	public SessionWarps getSessionWarps()
	{
		if (this.sessionWarps == null)
		{
			return new SessionWarps();
		}
		return this.sessionWarps;
	}
	
}
