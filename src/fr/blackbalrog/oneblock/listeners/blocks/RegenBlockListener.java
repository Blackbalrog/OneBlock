package fr.blackbalrog.oneblock.listeners.blocks;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.events.BreackBlockGeneratorEvent;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.roles.Role;
import fr.blackbalrog.oneblock.api.sessions.SessionIsland;
import fr.blackbalrog.oneblock.api.sessions.SessionIslandMember;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;
import fr.blackbalrog.oneblock.api.sessions.SessionPlayer;
import fr.blackbalrog.oneblock.world.OneBlockWorldManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RegenBlockListener implements Listener
{
	
	private DefaultConfiguration configuration = OneBlock.getInstance().getConfiguration();
	private DefaultConfiguration configurationLevel = OneBlock.getInstance().getIslandLevel();
	private Console console = OneBlock.getInstance().getConsole();
	private SessionManager sessionManager = OneBlock.getInstance().getSessionManager();
	
	@EventHandler
	public void onBlockBreak(BlockBreakEvent event)
	{
		Player player = event.getPlayer();
		Block block = event.getBlock();
		
		if (!block.getWorld().getName().equals(OneBlockWorldManager.WORLD_NAME)) return;
		
		SessionPlayer sessionPlayer = this.sessionManager.getSessionPlayer(player.getUniqueId());
		SessionIsland sessionIsland = sessionPlayer.getSessionIsland();
		
		if (sessionIsland == null || !this.hasBuildPermission(player, sessionIsland)) return;
		
		if (!block.getLocation().equals(sessionIsland.getLocationBlockRegen())) return;
		
		event.setCancelled(true);
		
		BreackBlockGeneratorEvent breackBlockGeneratorEvent = new BreackBlockGeneratorEvent(player, sessionIsland, block.getType());
		Bukkit.getServer().getPluginManager().callEvent(breackBlockGeneratorEvent);
		
		this.handleToolDurability(player);
		
		this.dropOldBlockItems(block, player.getInventory().getItemInMainHand());
		
		this.regenerateBlock(block, sessionIsland.getLevel());
	}
	
	// Vérifier les permissions de construction du joueur
	private boolean hasBuildPermission(Player player, SessionIsland island)
	{
		SessionIslandMember islandMember = island.getSessionIslandMember();
		return islandMember.getRole(player.getUniqueId()) == Role.OWNER || islandMember.getRole(player.getUniqueId()) == Role.MEMBER;
	}
	
	// Gérer la durabilité de l'outil
	private void handleToolDurability(Player player)
	{
		ItemStack tool = player.getInventory().getItemInMainHand();
		if (tool == null || !(tool.getItemMeta() instanceof Damageable meta)) return;
		
		int maxDurability = tool.getType().getMaxDurability();
		if (maxDurability <= 0) return;
		
		int newDamage = meta.getDamage() + 1;
		if (newDamage < maxDurability)
		{
			meta.setDamage(newDamage);
			tool.setItemMeta(meta);
		}
		else
		{
			player.getInventory().setItemInMainHand(null);
		}
	}
	
	// Déposer les objets du bloc cassé
	private void dropOldBlockItems(Block block, ItemStack tool)
	{
		Collection<ItemStack> drops = block.getDrops(tool);
		Location dropLocation = block.getLocation().add(0, 1, 0);
		
		for (ItemStack drop : drops)
		{
			Material type = drop.getType();
			for (int i = 0; i < drop.getAmount(); i++)
			{
				block.getWorld().dropItemNaturally(dropLocation, new ItemStack(type, 1));
			}
		}
	}
	
	// Régénérer le bloc cassé
	private void regenerateBlock(Block block, int level)
	{
		List<String> blockStrings;
		if (level <= 0)
		{
			blockStrings = this.configuration.getStringList("Island.default.blocks");
		}
		else
		{
			blockStrings = this.configurationLevel.getStringList("Level." + level + ".blocks");
		}
		
		if (blockStrings.isEmpty()) return;
		
		List<Material> materials = blockStrings.stream()
				.map(material -> {
					try
					{
						return Material.valueOf(material);
					}
					catch (IllegalArgumentException exeption)
					{
						this.console.setError("Material invalide dans la configuration: " + material);
						return null;
					}
				})
				.filter(material -> material != null)
				.toList();
		
		if (materials.isEmpty()) return;
		
		Material nextMaterial = materials.get(ThreadLocalRandom.current().nextInt(materials.size()));
		block.setType(nextMaterial);
	}
}
