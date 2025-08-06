package fr.blackbalrog.oneblock.world.island.utils;

public class GridPos
{
	public int x;
	public int z;
	
	public GridPos(int x, int z)
	{
		this.x = x;
		this.z = z;
	}
	@Override
	public boolean equals(Object o)
	{
		if (this == o) return true;
		if (!(o instanceof GridPos)) return false;
		GridPos other = (GridPos) o;
		return x == other.x && z == other.z;
	}
	@Override
	public int hashCode()
	{
		return 31 * x + z;
	}
}
