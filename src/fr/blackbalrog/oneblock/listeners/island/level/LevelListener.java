package fr.blackbalrog.oneblock.listeners.island.level;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.manager.SQLQueryManagerIsland;
import fr.blackbalrog.oneblock.api.events.BreackBlockGeneratorEvent;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class LevelListener implements Listener
{
	
	private String prefix = OneBlock.getInstance().getPrefix();
	private DefaultConfiguration configurationLevel = OneBlock.getInstance().getIslandLevel();
	
	@EventHandler
	public void onGainXp(BreackBlockGeneratorEvent event)
	{
		
		Player player = event.getPlayer();
		
		SessionIsland sessionIsland = event.getSessionIsland();
		if (sessionIsland == null) return;
		
		int currentLevel = sessionIsland.getLevel();
		String nextLevelKey = String.valueOf(currentLevel + 1);
		
		ConfigurationSection levelsSection = this.configurationLevel.getConfigurationSection("Level");
		if (levelsSection == null || !levelsSection.contains(nextLevelKey)) return;
		
		ConfigurationSection level = levelsSection.getConfigurationSection(nextLevelKey);
		if (level == null) return;
		
		int countBreakBlockGenerator = sessionIsland.getCountBreakBlockGenerator();
		sessionIsland.setCountBreakBlockGenerator(countBreakBlockGenerator + 1);
		
		int blocksBroken = sessionIsland.getCountBreakBlockGenerator();
		int required = level.getInt("required.generator.break");
		
		if (required == -1 || blocksBroken < required)
		{
			// ----------------- REGISTER FILE SQL---------------------
			
			SQLQueryManagerIsland sqlQueryManagerIsland = new SQLQueryManagerIsland();
			sqlQueryManagerIsland.saveQueryIslandToFile(sessionIsland);
			return;
		}
		
		sessionIsland.setLevel(currentLevel + 1);
		sessionIsland.setCountBreakBlockGenerator(0);
		
		// ----------------- REGISTER FILE SQL---------------------
		
		SQLQueryManagerIsland sqlQueryManagerIsland = new SQLQueryManagerIsland();
		sqlQueryManagerIsland.saveQueryIslandToFile(sessionIsland);
		
		String grade = level.getString("gain.grade", "").replace("&", "§");
		player.sendMessage(this.prefix + "§7Votre île est passée au niveau §a" + (currentLevel + 1) + " §7(" + grade + "§7)");
		
		for (String command : level.getStringList("gain.commandes"))
		{
			if (!command.isBlank())
			{
				Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", player.getName()));
			}
		}
	}
}
