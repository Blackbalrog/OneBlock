package fr.blackbalrog.oneblock.api.database.builder;

import org.bukkit.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseBuilder extends ADatabase
{

	private String tableName;
	private List<String> list;
	
	public DatabaseBuilder()
	{
	
	}
	
	public DatabaseBuilder(String tableName)
	{
		this.tableName = tableName;
		this.list = new ArrayList<>();
	}
	
	public DatabaseBuilder addStatement(String sql)
	{
		String statement = sql.replace("{table}", tableName)
				.replaceAll("ADD COLUMN (\\w+)", "ADD COLUMN IF NOT EXISTS $1");
		list.add(statement);
		return this;
	}
	
	/**
	 *
	 * @param table
	 * @param where = first colomne
	 * @param colomne = selected colomne
	 * @param id
	 * @return
	 */
	public int getInt(String table, String where, String colomne, UUID id)
	{
		String sql = "SELECT " + colomne + " FROM " + table + " WHERE " + where + " = ?;";
		try
		{
			return super.withConnectionRetry(connexion ->
			{
				try (PreparedStatement preparedStatement = connexion.prepareStatement(sql))
				{
					preparedStatement.setString(1, id.toString());
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						return resultSet.next() ? resultSet.getInt(colomne) : -1;
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur:");
			super.getConsole().setError("Impossible de récupèrer la valeur Int");
			super.getConsole().setError("Table: " + table);
			super.getConsole().setError("Colomne: " + colomne);
			super.getConsole().setError("ID: " + id);
			super.getConsole().setError("Message: " + exeption.getMessage());
			return -1;
		}
	}
	
	public String getString(String table, String where, String colomne, UUID id)
	{
		String sql = "SELECT " + colomne + " FROM " + table + " WHERE " + where + " = ?;";
		try
		{
			return super.withConnectionRetry(connexion -> {
				try (PreparedStatement preparedStatement = connexion.prepareStatement(sql))
				{
					preparedStatement.setString(1, id.toString());
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						return resultSet.next() ? resultSet.getString(colomne) : null;
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur:");
			super.getConsole().setError("Impossible de récupèrer la valeur String");
			super.getConsole().setError("Table: " + table);
			super.getConsole().setError("Colomne: " + colomne);
			super.getConsole().setError("ID: " + id);
			super.getConsole().setError("Message: " + exeption.getMessage());
			return null;
		}
	}
	
	public UUID getUUID(String table, String where, String colomne, UUID id)
	{
		String sql = "SELECT " + colomne + " FROM " + table + " WHERE " + where + " = ?;";
		try
		{
			return super.withConnectionRetry(conn -> {
				try (PreparedStatement preparedStatement = conn.prepareStatement(sql))
				{
					preparedStatement.setString(1, id.toString());
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						return resultSet.next() ? UUID.fromString(resultSet.getString(colomne)) : null;
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur:");
			super.getConsole().setError("Impossible de récupèrer la valeur UUID");
			super.getConsole().setError("Table: " + table);
			super.getConsole().setError("Colomne: " + colomne);
			super.getConsole().setError("ID: " + id);
			super.getConsole().setError("Message: " + exeption.getMessage());
			return null;
		}
	}
	
	public Location getLocation(String table, String where, String colomne, UUID id)
	{
		String sql = "SELECT " + colomne + " FROM " + table + " WHERE " + where + " = ?;";
		try
		{
			return super.withConnectionRetry(connexion -> {
				try (PreparedStatement preparedStatement = connexion.prepareStatement(sql))
				{
					preparedStatement.setString(1, id.toString());
					try (ResultSet resultSet = preparedStatement.executeQuery())
					{
						if (! resultSet.next())
							return null;
						
						String json = resultSet.getString(colomne);
						if (json == null)
							return null;
						
						var obj = new org.json.JSONObject(json);
						var world = org.bukkit.Bukkit.getWorld(obj.getString("world"));
						double x = obj.getDouble("x");
						double y = obj.getDouble("y");
						double z = obj.getDouble("z");
						float yaw = (float) obj.optDouble("yaw", 0.0);
						float pitch = (float) obj.optDouble("pitch", 0.0);
						return new Location(world, x, y, z, yaw, pitch);
					}
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur:");
			super.getConsole().setError("Impossible de récupèrer la valeur Location");
			super.getConsole().setError("Table: " + table);
			super.getConsole().setError("Colomne: " + colomne);
			super.getConsole().setError("ID: " + id);
			super.getConsole().setError("Message: " + exeption.getMessage());
			return null;
		}
	}
	
	
	/**
	 *
	 * @param table
	 * @param where = first colomne
	 * @param id
	 * @return
	 */
	public void deleteLine(String table, String where, UUID id)
	{
		String sql = "DELETE FROM " + table + " WHERE " + where + " = ?;";
		try
		{
			super.withConnectionRetry(connexion ->
			{
				try (PreparedStatement preparedStatement = connexion.prepareStatement(sql))
				{
					preparedStatement.setString(1, id.toString());
					preparedStatement.executeUpdate();
					return null;
				}
			});
		}
		catch (SQLException exeption)
		{
			super.getConsole().setError("Erreur:");
			super.getConsole().setError("Impossible de suppression:");
			super.getConsole().setError("Table: " + table);
			super.getConsole().setError("Colomne: " + where);
			super.getConsole().setError("ID: " + id);
			super.getConsole().setError("Message: " + exeption.getMessage());
		}
	}
	
	
	public void build()
	{
		for (String sql : this.list)
		{
			try
			{
				super.withConnectionRetry(connexion -> {
					try (Statement statement = connexion.createStatement())
					{
						statement.executeUpdate(sql);
						return null;
					}
				});
			}
			catch (SQLException exeption)
			{
				String message = exeption.getMessage();
				int errorCode = exeption.getErrorCode();
				if ((message != null && (message.contains("Duplicate column name")
						|| message.contains("Duplicate key name")
						|| message.contains("errno: 121")))
						|| errorCode == 121
						|| errorCode == 1005)
				{
					continue;
				}
				
				super.getConsole().setError("Erreur:");
				super.getConsole().setError("Impossible de construire le SQL:");
				super.getConsole().setError("§nSQL: " + sql);
				super.getConsole().setError("Message: " + exeption.getMessage());
			}
			
		}
		
	}
}
