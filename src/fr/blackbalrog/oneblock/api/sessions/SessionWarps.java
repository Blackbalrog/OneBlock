package fr.blackbalrog.oneblock.api.sessions;

import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SessionWarps
{
	private Map<String, Location> warps = new HashMap<>();
	
	public void addWarp(String name, Location location)
	{
		if (!warps.containsKey(name)) this.warps.put(name, location);
	}
	
	public Location getWarp(String name)
	{
		return this.warps.get(name);
	}
	
	public void removeWarp(String name)
	{
		this.warps.remove(name);
	}
	
	public Set<String> getWarpsName()
	{
		return this.warps.keySet();
	}
	
	public void clear()
	{
		this.warps.clear();
	}
	
	public Map<String, Location> getWarpsMap()
	{
		return this.warps;
	}
}
