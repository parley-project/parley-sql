package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import java.io.IOException;

import org.junit.Test;

public class SqlExpanderTest {

	private static String expand(String sql) throws IOException {
		return SqlExpander.include(sql, name -> name+"\n");
	}

	@Test
	public void nothingInFrontIsLost() throws IOException {
		assertEquals("select id, cols\n from t", expand("select id,--Include(cols) from t"));
		assertEquals("delete from t where 1=1 -- only this one\nand id=2\n",
				expand("delete from t where 1=1 -- only this one\n--Include(and id=2)"));
		assertEquals("cols\n", expand("--Include(cols)"));
	}

	@Test
	public void commentedOutIncludeStaysCommented() throws IOException {
		for(String sql : new String[] {"-- --Include(x)", "select 1 -- see --Include(x)", "/*\n--Include(x)\n*/",
				"select '--Include(x)'"}) {
			assertEquals(sql, expand(sql));
		}
	}

	@Test
	public void apostropheDoesNotHideALaterInclude() throws IOException {
		assertEquals("## don't\nx\n", expand("## don't\n--Include(x)"));
	}

	@Test
	public void includedTextMayInclude() throws IOException {
		assertEquals("b\n\n", SqlExpander.include("--Include(a)",
				name -> name.equals("a") ? "--Include(b)\n" : "b\n"));
	}
}
