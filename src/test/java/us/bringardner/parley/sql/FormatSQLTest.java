package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FormatSQLTest {

	@Test
	public void nonAsciiTextIsKept() {
		String sql = "select 'café – 日本 😀' from t";
		assertEquals(sql, FormatSQL.format(sql));
	}

	@Test
	public void extraCloseBracketIsKept() {
		assertEquals("select 1) from t))", FormatSQL.format("select 1) from t))"));
	}

	@Test
	public void bracketsOnOneLineStayOnOneLine() {
		assertEquals("select count(*) from t", FormatSQL.format("select count(*) from t"));
		assertEquals("select max(a)\nfrom t where b in (1,2)",
				FormatSQL.format("select max(a)\nfrom t where b in (1,2)"));
	}

	@Test
	public void bracketsOverSeveralLinesAreIndented() {
		assertEquals("in (\n\t1\n)", FormatSQL.format("in (\n1)"));
		assertEquals("in (\n\ta,\n\t(\n\t\tb\n\t)\n\t, c\n)\nx",
				FormatSQL.format("in (a,\n    (\nb), c) x"));
	}

	@Test
	public void indentationOutsideBracketsIsKept() {
		String sql = "select a,\n       b\nfrom t";
		assertEquals(sql, FormatSQL.format(sql));
	}

	@Test
	public void formattingAgainChangesNothing() {
		String[] parts = {"(", ")", "\n", "\r\n", " ", "\t", "a", ",", "'(\n'", "--x", "/*\n*/"};
		java.util.Random random = new java.util.Random(1);
		for(int test = 0; test < 20000; test++ ) {
			StringBuilder sql = new StringBuilder();
			for(int cnt = random.nextInt(20); cnt > 0; cnt-- ) {
				sql.append(parts[random.nextInt(parts.length)]);
			}
			String once = FormatSQL.format(sql.toString());
			assertEquals(sql.toString(), once, FormatSQL.format(once));
		}
	}

	@Test
	public void quotedTextAndCommentsAreNotChanged() {
		for(String sql : new String[] {
				"select '(a\nb)' from t",
				"select 'it''s (', 'x\\'(\n)' from t",
				"select \"(\n)\", `(\n)` from t",
				"select 1 -- (\nfrom t",
				"select 1 # don't (\nfrom t",
				"select /* (\n) */ 1",
				"select '(\n" }) {
			assertEquals(sql, FormatSQL.format(sql));
		}
	}
}
