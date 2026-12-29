package us.bringardner.parley.sql.database;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import us.bringardner.parley.sql.config.JarFileProfile;

public class TreeFixesTest {

	private static ResultSet rows(List<Map<String,Object>> rows) {
		int[] at = {-1};
		return (ResultSet)Proxy.newProxyInstance(TreeFixesTest.class.getClassLoader(), new Class<?>[] {ResultSet.class},
				(proxy, method, args) -> {
					switch (method.getName()) {
					case "next": return ++at[0] < rows.size();
					case "getString": return rows.get(at[0]).get(args[0]);
					case "getInt": return rows.get(at[0]).getOrDefault(args[0], 0);
					case "getBoolean": return false;
					default: return null;
					}
				});
	}

	/** answers: what each metadata method returns; a list is given as a result */
	@SuppressWarnings("unchecked")
	private static DatabaseMetaData metaData(Map<String,Object> answers) {
		return (DatabaseMetaData)Proxy.newProxyInstance(TreeFixesTest.class.getClassLoader(),
				new Class<?>[] {DatabaseMetaData.class}, (proxy, method, args) -> {
					Object ret = answers.get(method.getName());
					if( method.getReturnType() == ResultSet.class ) {
						return rows(ret == null ? List.of() : (List<Map<String,Object>>)ret);
					}
					if( method.getReturnType() == boolean.class ) {
						return ret != null;
					}
					return ret;
				});
	}

	private static Table table(String schema, String name, Map<String,Object> answers) {
		DatabaseMetaData md = metaData(answers);
		JarFileProfile profile = new JarFileProfile() {
			@Override
			public DatabaseMetaData getMetaData() throws SQLException {
				return md;
			}
		};
		return new Table(name, new Schema(schema, false, profile), "TABLE");
	}

	private static Map<String,Object> column(String name) {
		return Map.of("TABLE_SCHEM", "s", "TABLE_NAME", "t", "COLUMN_NAME", name, "TYPE_NAME", "int", "IS_NULLABLE", "NO");
	}

	private static Map<String,Object> indexPart(String name, int position) {
		return Map.of("INDEX_NAME", "i", "COLUMN_NAME", name, "ORDINAL_POSITION", position);
	}

	@Test
	public void anIndexMayStartWithAnExpression() throws SQLException {
		Table table = table("s", "t", Map.of("getColumns", List.of(column("id")),
				"getIndexInfo", List.of(indexPart("lower(name)", 1), indexPart("id", 2))));
		List<Column> parts = table.getIndexes().get(0).getColumns();
		assertEquals("lower(name)", new ColumnMutableTreeNode(null, parts.get(0)).toString());
		assertEquals("id", parts.get(1).getName());
	}

	@Test
	public void refreshKeepsTheKey() throws SQLException {
		Table table = table("s", "t", Map.of("getColumns", List.of(column("id")),
				"getPrimaryKeys", List.of(column("id"))));
		assertTrue(table.getColumns().get(0).isPK());
		table.refresh();
		assertTrue(table.getColumns().get(0).isPK());
	}

	@Test
	public void indexesAndSequencesAreNotTables() throws SQLException {
		List<Map<String,Object>> types = new java.util.ArrayList<>();
		for (String type : Arrays.asList("TABLE", "VIEW", "INDEX", "PARTITIONED INDEX", "PARTITIONED TABLE",
				"SEQUENCE", "TYPE", "TOAST TABLE", "MATERIALIZED VIEW")) {
			types.add(Map.of("TABLE_TYPE", type));
		}
		assertArrayEquals(new String[] {"TABLE", "VIEW", "PARTITIONED TABLE", "MATERIALIZED VIEW"},
				Schema.tableTypes(metaData(Map.of("getTableTypes", types))));
		assertEquals(null, Schema.tableTypes(metaData(Map.of())));
	}

	@Test
	public void namesAreQuotedOnlyWhenTheyHaveToBe() throws SQLException {
		SqlNames lower = new SqlNames(metaData(Map.of("getIdentifierQuoteString", "\"",
				"storesLowerCaseIdentifiers", true, "getSQLKeywords", "analyze")));
		assertEquals("name_1", lower.name("name_1"));
		assertEquals("\"Name\"", lower.name("Name"));
		assertEquals("\"order\"", lower.name("order"));
		assertEquals("\"analyze\"", lower.name("analyze"));
		assertEquals("\"a b\"", lower.name("a b"));
		assertEquals("\"a\"\"b\"", lower.name("a\"b"));
		assertEquals("s.\"user\"", lower.table(table("s", "user", Map.of())));
		SqlNames mySql = new SqlNames(metaData(Map.of("getIdentifierQuoteString", "`")));
		assertEquals("Name", mySql.name("Name"));
		assertEquals("`order`", mySql.name("order"));
		assertEquals("order", new SqlNames(metaData(Map.of("getIdentifierQuoteString", " "))).name("order"));
	}
}
