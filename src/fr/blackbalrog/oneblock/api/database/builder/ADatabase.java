package fr.blackbalrog.oneblock.api.database.builder;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.connection.Database;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;

import java.sql.Connection;

public abstract class ADatabase
{
	
	public Connection getConnection()
	{
		return OneBlock.getInstance().getDatabase().getConnection();
	}
	
	public Database getDatabase()
	{
		return OneBlock.getInstance().getDatabase();
	}
	
	public SessionManager getSessionManager()
	{
		return OneBlock.getInstance().getSessionManager();
	}
	
	public Console getConsole()
	{
		return OneBlock.getInstance().getConsole();
	}
	
	public DefaultConfiguration getConfiguration()
	{
		return OneBlock.getInstance().getConfiguration();
	}
}
