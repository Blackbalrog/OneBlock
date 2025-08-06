package fr.blackbalrog.oneblock.api.database.libs;

import fr.blackbalrog.oneblock.api.database.builder.ADatabase;
import fr.blackbalrog.oneblock.api.database.builder.DatabaseBuilder;

public class IslandWarpDatabase extends ADatabase
{
	
	public void createTableWarps()
	{
		new DatabaseBuilder("warps")
				.addStatement("CREATE TABLE IF NOT EXISTS {table} (island_id CHAR(36) PRIMARY KEY)")
				
				.addStatement("ALTER TABLE {table} ADD COLUMN warp_name     VARCHAR(36) NOT NULL") // warp_name
				.addStatement("ALTER TABLE {table} ADD COLUMN location      TEXT        NOT NULL") // location
				.addStatement("ALTER TABLE {table} ADD COLUMN created_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP") // created_at
				.build();
	}
	
	
	
}
