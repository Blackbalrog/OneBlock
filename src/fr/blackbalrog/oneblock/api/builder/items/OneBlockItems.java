package fr.blackbalrog.oneblock.api.builder.items;

import fr.blackbalrog.oneblock.api.builder.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

public class OneBlockItems
{
	
	public ItemStack itemBlockRegen()
	{
		ItemBuilder itemBuilder = new ItemBuilder(Material.STICK)
				.setName("§aNeutron 2000")
				.setLores(List.of("", "§7Permet de changer l'emplacement", "§7du block regénération"));
		itemBuilder.build();
		return itemBuilder.getItemStack();
	}
	
}
