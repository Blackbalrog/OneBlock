package fr.blackbalrog.oneblock.api.listener.permission;

public enum Permissions
{
	BLOCK_BREAK("BLOCK_BREAK"),
	BLOCK_PLACE("BLOCK_PLACE"),
	INTERACT("INTERACT");
	
	private String permission;
	
	Permissions(String permission)
	{
		this.permission = permission;
	}
	
	public String getPermission()
	{
		return this.permission;
	}
	
	@Override
	public String toString()
	{
		return this.permission;
	}
}
