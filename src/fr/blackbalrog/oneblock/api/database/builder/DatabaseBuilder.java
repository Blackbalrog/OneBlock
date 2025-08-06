package fr.blackbalrog.oneblock.api.database.builder;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseBuilder extends ADatabase
{

	private String tableName;
	private List<String> list;
	
	public DatabaseBuilder(String tableName)
	{
		this.tableName = tableName;
		this.list = new ArrayList<>();
	}

	public DatabaseBuilder addStatement(String sql)
	{
		this.list.add(sql.replace("{table}", this.tableName));
		return this;
	}
	
	public void build()
	{
		for (String objet : this.list)
		{
			try (Statement statement = super.getConnection().createStatement())
			{
				statement.executeUpdate(objet);
			}
			catch (SQLException exeption)
			{
				super.getConsole().setError("Erreur sur l'exécution de la commande SQL ('" + objet + "'): " + exeption.getMessage());
				if (super.getDatabase().isDisconnected())
				{
					super.getDatabase().connect();
				}
			}
		}
	}
}
