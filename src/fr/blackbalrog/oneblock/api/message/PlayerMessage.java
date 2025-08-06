package fr.blackbalrog.oneblock.api.message;

public class PlayerMessage
{

	public static String isNotThisIsland()
	{
		return "§7Se n'est pas vôtre île";
	}

	public static String hasNotPermission()
	{
		return "§7Vous n'avez pas la permission";
	}
	
	public static String targetIsNotOnline(String targetName)
	{
		return "§c" + targetName + " §7joueur n'est pas en ligne";
	}
	
}
