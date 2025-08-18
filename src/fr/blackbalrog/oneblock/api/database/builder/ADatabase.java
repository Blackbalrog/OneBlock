package fr.blackbalrog.oneblock.api.database.builder;

import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.configurations.DefaultConfiguration;
import fr.blackbalrog.oneblock.api.database.connection.Database;
import fr.blackbalrog.oneblock.api.database.connection.functions.SQLFunction;
import fr.blackbalrog.oneblock.api.message.Console;
import fr.blackbalrog.oneblock.api.sessions.SessionManager;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class ADatabase
{
	
	public Connection getConnection() throws SQLException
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
	
	protected <T> T withConnectionRetry(SQLFunction<Connection, T> work) throws SQLException
	{
		int attempts = 0;
		while (true)
		{
			attempts++;
			try (Connection connexion = this.getConnection())
			{
				return work.apply(connexion);
			}
			catch (SQLException exeption)
			{
				// SQLState "08xxx" = erreurs de connexion/transport -> souvent safe à retenter
				String sqlState = exeption.getSQLState();
				boolean transientConnError = sqlState != null && sqlState.startsWith("08");
				if (attempts < 2 && transientConnError)
				{
					continue; // Hikari a déjà écarté la connexion morte, on ré-essaie
				}
				throw exeption;
			}
		}
	}
}
