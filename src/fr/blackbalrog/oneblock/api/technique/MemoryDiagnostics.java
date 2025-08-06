package fr.blackbalrog.oneblock.api.technique;

import fr.blackbalrog.oneblock.OneBlock;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;

public class MemoryDiagnostics
{
	public static List<String> printDiagnostics()
	{
		List<String> list = new ArrayList<>();
		
		Runtime runtime = Runtime.getRuntime();
		
		long used = runtime.totalMemory() - runtime.freeMemory();
		long max = runtime.maxMemory();
		
		list.add("§7Mémoire utilisée: §e" + toMb(used) + " MB / " + toMb(max) + " MB");
		
		// Comptes sessions
		int countSessionPlayers = OneBlock.getInstance().getSessionManager().getSessionPlayerMap().size();
		int countSessionIslands = OneBlock.getInstance().getSessionManager().getSessionIslandIdMap().size();
		//int warps = SessionWarps.getInstanceCount();
		
		list.add("§6--- Détails sessions ---");
		list.add("§7SessionIsland: §e" + countSessionPlayers + " §8(~" + (countSessionPlayers * 4) + " Ko)");
		list.add("§7SessionIsland: §e" + countSessionIslands + " §8(~" + (countSessionIslands * 8) + " Ko)");
		//list.add("§7SessionWarps : §e" + warps + " §8(~" + (warps * 1) + " Ko)");
		
		return list;
	}
	
	private static String toMb(long bytes)
	{
		return String.format("%.2f", bytes / 1024.0 / 1024.0);
	}
}
