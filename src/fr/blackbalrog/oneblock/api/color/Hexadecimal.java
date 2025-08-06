package fr.blackbalrog.oneblock.api.color;

import org.bukkit.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.awt.Color;

public class Hexadecimal
{
	private final static Pattern pattern = Pattern.compile("#[A-Fa-f0-9]{6}");
	
	public static String format(String message)
	{
		Matcher match = pattern.matcher(message);
		
		while (match.find())
		{
			String color = message.substring(match.start(), match.end());
			message = message.replace(color, "§x" + color.substring(1).replaceAll(".", "§$0"));
			match = pattern.matcher(message);
		}
		return ChatColor.translateAlternateColorCodes('&', message);  // Traduction des codes de couleur classiques
	}
	
	public static String setDegrader(String message, String startHex, String endHex)
	{
		Color startColor = Color.decode(startHex);
		Color endColor = Color.decode(endHex);
		
		int length = message.length();
		if (length == 0) return message;
		
		StringBuilder builder = new StringBuilder();
		
		for (int i = 0; i < length; i++)
		{
			float ratio = (float) i / (length - 1);
			int red = (int) (startColor.getRed() * (1 - ratio) + endColor.getRed() * ratio);
			int green = (int) (startColor.getGreen() * (1 - ratio) + endColor.getGreen() * ratio);
			int blue = (int) (startColor.getBlue() * (1 - ratio) + endColor.getBlue() * ratio);
			
			Color interpolatedColor = new Color(red, green, blue);
			String hexColor = String.format("#%02X%02X%02X", interpolatedColor.getRed(), interpolatedColor.getGreen(), interpolatedColor.getBlue());
			
			builder.append("§x").append(hexColor.substring(1).replaceAll(".", "§$0")).append(message.charAt(i));  // Application de la couleur hexadécimale
		}
		
		return builder.toString();
	}
}
