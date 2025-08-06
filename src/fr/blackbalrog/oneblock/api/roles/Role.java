package fr.blackbalrog.oneblock.api.roles;

public enum Role
{
	OWNER("OWNER"),
	MEMBER("MEMBER"),
	TRUSTED("TRUSTED"),
	VISITER("VISITER");
	
	String role;
	
	Role(String role)
	{
		this.role = role;
	}
}
