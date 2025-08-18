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
		HikariConfig hikariConfig = new HikariConfig();
		String jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + dbName
				+ "?useSSL=false"
				+ "&serverTimezone=UTC"
				+ "&tcpKeepAlive=true"
				+ "&useUnicode=true&characterEncoding=utf8"
				+ "&rewriteBatchedStatements=true";
		
		hikariConfig.setJdbcUrl(jdbcUrl);
		hikariConfig.setUsername(username);
		hikariConfig.setPassword(password);
		
		// Taille de pool raisonnable pour un plugin Spigot
		hikariConfig.setMaximumPoolSize(5);
		hikariConfig.setMinimumIdle(1);
		
		// Timeouts du pool
		hikariConfig.setConnectionTimeout(10_000);   // attendre 10s max pour une connexion
		hikariConfig.setValidationTimeout(5_000);
		
		// IMPORTANT: tous < wait_timeout MySQL
		hikariConfig.setMaxLifetime(1_700_000);     // ~28 min : on remplace AVANT que MySQL coupe
		hikariConfig.setIdleTimeout(300_000);       // 5 min : les connexions inactives sont fermées
		hikariConfig.setKeepaliveTime(120_000);     // ping périodique pour éviter l’endormissement
		hikariConfig.setValidationTimeout(5_000);   // délai max pour valider une connexion
		hikariConfig.setLeakDetectionThreshold(20_000); // log si une connexion reste ouverte > 20s
		// Laisse Hikari utiliser JDBC4 isValid(); sinon :
		hikariConfig.setConnectionTestQuery("SELECT 1"); // si tu préfères un test explicite
		// (optionnel)
		hikariConfig.addDataSourceProperty("tcpKeepAlive", "true");
		
		// Perfs MySQL courantes
		hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
		hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
		hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
		
		// Optionnel: utile pour diagnostiquer une connexion empruntée trop longtemps
		// config.setLeakDetectionThreshold(20_000); // 20s
		
		this.dataSource = new HikariDataSource(hikariConfig);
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
	// Database.java
	public Connection getConnection() throws SQLException
	{
		// Hikari rend déjà une connexion valide (il teste via JDBC4 / ou ta test query)
		return this.dataSource.getConnection();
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
	
	public HikariDataSource getDataSource()
	{
		return this.dataSource;
	}
}
