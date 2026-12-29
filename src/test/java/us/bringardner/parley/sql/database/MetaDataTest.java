package us.bringardner.parley.sql.database;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Proxy;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import us.bringardner.parley.sql.config.JarFileProfile;

/** What the database tree asks the driver for. */
public class MetaDataTest {

	private final List<String> asked = new ArrayList<>();

	private static ResultSet rows(List<Map<String,Object>> rows) {
		int[] at = {-1};
		return (ResultSet)Proxy.newProxyInstance(MetaDataTest.class.getClassLoader(), new Class<?>[] {ResultSet.class},
				(proxy, method, args) -> {
					switch (method.getName()) {
					case "next": return ++at[0] < rows.size();
					case "getString": return rows.get(at[0]).get(args[0]);
					case "getInt": return rows.get(at[0]).getOrDefault(args[0], 0);
					default: return null;
					}
				});
	}

	private JarFileProfile profile(List<Map<String,Object>> columns) {
		DatabaseMetaData md = (DatabaseMetaData)Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] {DatabaseMetaData.class}, (proxy, method, args) -> {
					if( method.getName().equals("getColumns")) {
						asked.add(Arrays.toString(args));
						return rows(columns);
					}
					return rows(new ArrayList<>());
				});
		return new JarFileProfile() {
			@Override
			public DatabaseMetaData getMetaData() throws SQLException {
				return md;
			}
		};
	}

	private static Map<String,Object> column(String schema, String table, String name) {
		return Map.of("TABLE_SCHEM", schema, "TABLE_NAME", table, "COLUMN_NAME", name, "IS_NULLABLE", "NO");
	}

	@Test
	public void schemaIsNotPassedAsTheCatalog() throws SQLException {
		Schema schema = new Schema("public", false, profile(List.of(column("public", "a_b", "id"),
				column("public", "axb", "other"), column("elsewhere", "a_b", "other"))));
		Table table = new Table("a_b", schema, "TABLE");
		assertEquals(1, table.getColumns().size());
		assertEquals("public.a_b.id", table.getColumns().get(0).getFullName());
		assertEquals("[null, public, a_b, null]", asked.get(0));
	}

	@Test
	public void catalogIsPassedAsTheCatalog() throws SQLException {
		new Table("t", new Schema("shop", true, profile(new ArrayList<>())), "TABLE").getColumns();
		assertEquals("[shop, null, t, null]", asked.get(0));
	}

	@Test
	public void databaseWithoutSchemasHasOneGroupOfTables() throws SQLException {
		DatabaseMutableTreeNode root = new DatabaseMutableTreeNode("s", profile(new ArrayList<>()));
		assertEquals(1, root.getChildCount());
		assertEquals("Tables", root.getChildAt(0).toString());
		Schema schema = ((SchemaMutableTreeNode)root.getChildAt(0)).getSchema();
		assertEquals("t", new Table("t", schema, "TABLE").getFullName());
	}
}
