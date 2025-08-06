package fr.blackbalrog.oneblock.api.database.connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.blackbalrog.oneblock.OneBlock;
import fr.blackbalrog.oneblock.api.message.Console;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Database
{
	
	private HikariDataSource dataSource;
	private Console console = OneBlock.getInstance().getConsole();
	
	public Database()
	{
		// Charger la configuration pour la base de données depuis le fichier config.yml
		String host = OneBlock.getInstance().getConfiguration().getString("Database.hote");
		String dbName = OneBlock.getInstance().getConfiguration().getString("Database.databaseName");
		String username = OneBlock.getInstance().getConfiguration().getString("Database.username");
		String password = OneBlock.getInstance().getConfiguration().getString("Database.password");
		int port = OneBlock.getInstance().getConfiguration().getInt("Database.port");
		
		// Configurer HikariCP
		HikariConfig config = new HikariConfig();
		config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&serverTimezone=UTC");
		config.setUsername(username);
		config.setPassword(password);
		config.setMaximumPoolSize(50); // Nombre maximum de connexions dans le pool
		config.setConnectionTimeout(30000); // Timeout de connexion
		config.setIdleTimeout(600000); // Timeout d'inactivité des connexions
		config.setMaxLifetime(1800000); // Durée de vie maximale d'une connexion
		
		// Initialiser le pool de connexions
		this.dataSource = new HikariDataSource(config);
	}
	
	// Méthode pour se connecter explicitement à la base de données (optionnelle)
	public void connect()
	{
		try
		{
			// On essaie de récupérer une connexion à la base de données
			try (Connection connection = this.getConnection())
			{
				if (connection != null)
				{
					this.console.setDebug("Connexion à la base de données réussie");
				}
			}
		}
		catch (SQLException exeption)
		{
			//this.console.setError("Erreur lors de la connexion à la base de données: " + exeption.getMessage());
		}
	}
	
	
	// Méthode pour obtenir une connexion
	public Connection getConnection()
	{
		try
		{
			Connection connection = dataSource.getConnection();
			if (connection != null && connection.isValid(2))
			{
				return connection;  // Retourne la connexion si elle est valide
			}
		}
		catch (SQLException exeption)
		{
			//this.console.setError("Erreur lors de la récupération de la connexion à la base de données: " + exeption.getMessage());
		}
		return null;  // Si la connexion est invalide ou null
	}
	
	
	// Méthode pour fermer le pool de connexions
	public void disconnect()
	{
		if (dataSource != null)
		{
			dataSource.close();
			this.console.setDebug("Le pool de connexions a été fermé");
		}
	}
	
	// Méthode pour vérifier si la connexion est fermée
	public boolean isDisconnected()
	{
		try (Connection connection = this.getConnection())
		{
			return connection == null || connection.isClosed();
		}
		catch (SQLException exeption)
		{
			return true;
		}
	}
	
	// Méthode pour maintenir la connexion active (ping périodique)
	public void startKeepAlive()
	{
		Executors.newScheduledThreadPool(1).scheduleAtFixedRate(() -> {
			try (Connection connection = this.getConnection())
			{
				if (connection != null && !connection.isClosed())
				{
					connection.createStatement().executeQuery("SELECT 1");
					//this.console.setDebug("Connexion maintenue active");
				}
			}
			catch (SQLException exeption)
			{
				this.console.setError("Erreur lors du ping de la base de données: " + exeption.getMessage());
			}
		}, 0, 30, TimeUnit.MINUTES);
	}
}
