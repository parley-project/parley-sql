package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class TextBlockTest {

	private static final String TEXT = "select 1\nfrom a\n  \nselect \u00e9\n\n";

	private static String at(int cursor) {
		int[] block = TextBlock.around(TEXT, cursor);
		return TEXT.substring(block[0], block[1]);
	}

	@Test
	public void theBlockTheCursorIsIn() {
		for(int cursor = 0; cursor <= TEXT.indexOf("  \n")-1; cursor++) {
			assertEquals("select 1\nfrom a", at(cursor));
		}
		assertEquals("select \u00e9", at(TEXT.indexOf("select \u00e9")));
	}

	@Test
	public void aBlankLineTakesTheBlockAbove() {
		assertEquals("select 1\nfrom a", at(TEXT.indexOf("  \n")+1));
		assertEquals("select \u00e9", at(TEXT.length()));
	}

	@Test
	public void nothingToRun() {
		assertNull(TextBlock.around("", 0));
		assertNull(TextBlock.around("\n \n", 3));
		assertNull(TextBlock.around("\n\nselect 1", 0));
	}
}
