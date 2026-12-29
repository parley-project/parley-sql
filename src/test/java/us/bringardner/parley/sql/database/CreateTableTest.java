package us.bringardner.parley.sql.database;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Proxy;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import us.bringardner.parley.sql.config.JarFileProfile;

public class CreateTableTest {

	private static ResultSet rows(List<Map<String,Object>> rows) {
		int[] at = {-1};
		return (ResultSet)Proxy.newProxyInstance(CreateTableTest.class.getClassLoader(), new Class<?>[] {ResultSet.class},
				(proxy, method, args) -> {
					switch (method.getName()) {
					case "next": return ++at[0] < rows.size();
					case "getString": return rows.get(at[0]).get(args[0]);
					case "getInt": return rows.get(at[0]).getOrDefault(args[0], 0);
					default: return null;
					}
				});
	}

	private static Map<String,Object> column(String name, int type, String typeName, int size, int digits, String nullable) {
		return Map.of("TABLE_NAME", "t", "COLUMN_NAME", name, "DATA_TYPE", type, "TYPE_NAME", typeName,
				"COLUMN_SIZE", size, "DECIMAL_DIGITS", digits, "IS_NULLABLE", nullable);
	}

	private static String create(List<Map<String,Object>> columns, List<Map<String,Object>> key) throws SQLException {
		DatabaseMetaData md = (DatabaseMetaData)Proxy.newProxyInstance(CreateTableTest.class.getClassLoader(),
				new Class<?>[] {DatabaseMetaData.class}, (proxy, method, args) -> {
					switch (method.getName()) {
					case "getColumns": return rows(columns);
					case "getPrimaryKeys": return rows(key);
					case "getIdentifierQuoteString": return "\"";
					case "getSQLKeywords": return "";
					default: return method.getReturnType() == boolean.class ? false : null;
					}
				});
		JarFileProfile profile = new JarFileProfile() {
			@Override
			public DatabaseMetaData getMetaData() throws SQLException {
				return md;
			}
		};
		return CreateTable.of(new Table("t", new Schema("", false, profile), "TABLE"), new SqlNames(md));
	}

	@Test
	public void lengthsAndAKeyOfTwoColumns() throws SQLException {
		String sql = create(List.of(
				column("a", Types.INTEGER, "int4", 10, 0, "NO"),
				column("b", Types.VARCHAR, "varchar", 20, 0, "NO"),
				column("note", Types.VARCHAR, "text", Integer.MAX_VALUE, 0, "YES"),
				column("extra", Types.VARCHAR, "varchar", Integer.MAX_VALUE, 0, "YES"),
				column("price", Types.NUMERIC, "numeric", 8, 2, "YES"),
				column("free", Types.NUMERIC, "numeric", 0, 0, "YES")),
				// by name, as a driver gives them: b comes first in the key
				List.of(Map.of("COLUMN_NAME", "a", "KEY_SEQ", 2), Map.of("COLUMN_NAME", "b", "KEY_SEQ", 1)));
		assertEquals("CREATE TABLE t (\n\ta int4 NOT NULL,\n\tb varchar(20) NOT NULL,\n\tnote text,"
				+ "\n\textra varchar,\n\tprice numeric(8,2),\n\tfree numeric,\n\tPRIMARY KEY (b, a)\n)\n", sql);
	}

	@Test
	public void aKeyOfOneColumnIsDeclaredWithIt() throws SQLException {
		assertEquals("CREATE TABLE t (\n\tid int NOT NULL PRIMARY KEY\n)\n",
				create(List.of(column("id", Types.INTEGER, "int", 10, 0, "NO")),
						List.of(Map.of("COLUMN_NAME", "id", "KEY_SEQ", 1))));
	}
}
