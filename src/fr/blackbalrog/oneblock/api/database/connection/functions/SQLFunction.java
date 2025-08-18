package fr.blackbalrog.oneblock.api.database.connection.functions;

import java.sql.SQLException;

@FunctionalInterface
public interface SQLFunction<T, R>
{
	R apply(T t) throws SQLException;
}
