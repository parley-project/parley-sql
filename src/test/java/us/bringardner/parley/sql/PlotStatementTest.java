package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PlotStatementTest {

	@Test
	public void sqlOnTheSameLineIsKept() {
		String sql = "delete from t\nwhere id=1 /* plot id as bar chart by v */";
		PlotStatement found = PlotStatement.find(sql);
		assertEquals(sql, found.sql);
		assertEquals("id", found.matcher.group("data"));
		assertEquals("v", found.matcher.group("yaxis"));
	}

	@Test
	public void theEndOfACommentIsNotPartOfAFormat() {
		PlotStatement found = PlotStatement.find("/*plot a as pie chart by b yformat=currency*/");
		assertEquals("currency", found.matcher.group("yformat"));
	}

	@Test
	public void statementOverSeveralLines() {
		PlotStatement found = PlotStatement.find("select 1\n/*\nplot name, amount\nas pie chart by dt\n*/");
		assertEquals("name", found.matcher.group("name"));
		assertTrue(ParleySqlApplication.hasNoSql(PlotStatement.find("-- plot a as bar chart by b").sql));
	}

	@Test
	public void statementWithoutACommentIsTakenOut() {
		PlotStatement found = PlotStatement.find("select a,b from t\nplot a as bar chart by b;\n");
		assertEquals("select a,b from t\n\n", found.sql);
		assertEquals("a", found.matcher.group("data"));
	}

	@Test
	public void wordsInQuotesAreNotAStatement() {
		String sql = "select 'plot a as bar chart by b' from t";
		PlotStatement found = PlotStatement.find(sql);
		assertNull(found.matcher);
		assertEquals(sql, found.sql);
	}
}
