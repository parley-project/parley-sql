package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.regex.Pattern;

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
	public void replacementIsTakenAsTyped() {
		for(String value : new String[] {"c:\\temp\\new", "$abc", "cost $", "$1", "${x}", "a\\$b"}) {
			assertEquals("["+value+"]", SqlExpander.replace(Pattern.compile("x"), "[x]", value));
		}
	}

	@Test
	public void replacementMayUseAGroup() {
		assertEquals("b.a $3", SqlExpander.replace(Pattern.compile("(a)\\.(b)"), "a.b", "$2.$1 $3"));
		assertEquals("[x1]", SqlExpander.replace(Pattern.compile("(?<n>\\d)"), "[1]", "x${n}"));
	}

	@Test
	public void includesThatGoRoundInACircleAreReported() {
		for(String[] files : new String[][] {{"--Include(a)", "--Include(a)"}, {"--Include(b)", "--Include(a)"}}) {
			IOException e = assertThrows(IOException.class,
					() -> SqlExpander.include("--Include(a)", name -> name.equals("a") ? files[0] : files[1]));
			assertTrue(e.getMessage(), e.getMessage().contains("circle: a -> "));
		}
	}

	@Test
	public void theSameFileMayBeIncludedTwice() throws IOException {
		assertEquals("a\n a\n", expand("--Include(a) --Include(a)"));
	}

	@Test
	public void includedTextMayInclude() throws IOException {
		assertEquals("b\n\n", SqlExpander.include("--Include(a)",
				name -> name.equals("a") ? "--Include(b)\n" : "b\n"));
	}
}
