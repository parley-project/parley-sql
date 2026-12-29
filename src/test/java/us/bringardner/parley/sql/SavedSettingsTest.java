package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** Parameters and replacements come back from a file as they were. */
public class SavedSettingsTest {

	@Test
	public void parameterValues() {
		for(String value : new String[] {"", "a~b", "~", "two\nlines\r\n", "back\\n\\slash", "null", null,
				"a\\~\nb"}) {
			JdbcParameterController saved = new JdbcParameterController();
			saved.addParameter("String", value);
			String line = "--"+saved.getParameters()[0].toString();
			assertEquals(-1, line.indexOf('\n'));

			JdbcParameterController read = new JdbcParameterController();
			read.addParameter(line);
			assertEquals(value, read.getParameters()[0].getValue());
		}
	}

	@Test
	public void filesSavedEarlierReadAsBefore() {
		JdbcParameterController read = new JdbcParameterController();
		read.addParameter("--String~C:\\new");
		read.addParameter("--Integer~null");
		// left over from a value with line breaks: not a parameter
		read.addParameter("second line");
		read.addParameter("more~text");
		JdbcParameterController.Parameter[] params = read.getParameters();
		assertEquals(2, params.length);
		assertEquals("C:\\new", params[0].getValue());
		assertNull(params[1].getValue());
	}

	@Test
	public void replacements() {
		for(String[] pair : new String[][] {{"a", ""}, {"a", "x~y"}, {"a~b", "c"}, {"a", "two\nlines"},
				{"\\d+", "\\n"}, {"a~", "\\~\n"}}) {
			MacroController saved = new MacroController();
			saved.addMacro(pair[0], pair[1]);
			String line = "--"+saved.getMacros()[0];
			assertEquals(-1, line.indexOf('\n'));

			MacroController read = new MacroController();
			read.addMacro(line);
			assertEquals(pair[0], read.getMacros()[0].target);
			assertEquals(pair[1], read.getMacros()[0].value);
		}
	}
}
