package us.bringardner.parley.sql;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.math.BigDecimal;

import org.junit.Test;

public class SettingsBlockTest {

	private static final String SQL = "select ?\n";

	private static SettingsBlock.Saved roundTrip(JdbcParameterController parameters, MacroController macros) {
		String block = SettingsBlock.write(parameters.getParameters(), macros.getMacros());
		// nothing inside may end the comment or start another
		assertEquals(block.length()-3, block.indexOf("*/"));
		assertEquals(0, block.lastIndexOf("/*"));
		return SettingsBlock.read(SQL+"\n"+block);
	}

	@Test
	public void valuesComeBack() {
		for(String value : new String[] {"", null, "null", "a~b", "two\nlines\r\n", "\\ \" /* */ /*/ \u00e9 $x", "42"}) {
			JdbcParameterController parameters = new JdbcParameterController();
			parameters.addParameter("String", value);
			SettingsBlock.Saved saved = roundTrip(parameters, new MacroController());
			assertEquals(SQL, saved.sql);
			assertArrayEquals(new String[] {"String", value}, saved.parameters.get(0));
		}
	}

	@Test
	public void numbersKeepEveryDigitAndMistakesStayAsTyped() {
		JdbcParameterController parameters = new JdbcParameterController();
		parameters.addParameter("Decimal", "12345678901234567.890");
		parameters.addParameter("Integer", "12,50");
		parameters.addParameter("Date", "12/28/2026");
		String block = SettingsBlock.write(parameters.getParameters(), new MacroController().getMacros());
		assertEquals(true, block.contains("\"value\":12345678901234567.890}"));

		JdbcParameterController read = new JdbcParameterController();
		for(String[] parameter : SettingsBlock.read("\n"+block).parameters) {
			read.addParameter(parameter[0], parameter[1]);
		}
		assertEquals(new BigDecimal("12345678901234567.890"), read.getParameters()[0].getValue());
		assertEquals("12,50", read.getParameters()[1].getValue());
		assertEquals(parameters.asText(), read.asText());
	}

	@Test
	public void replaceEntriesAndTextAfterTheBlock() {
		MacroController macros = new MacroController();
		macros.addMacro("a~*/", "\\d\n");
		SettingsBlock.Saved saved = roundTrip(new JdbcParameterController(), macros);
		assertArrayEquals(new String[] {"a~*/", "\\d\n"}, saved.replace.get(0));

		String block = SettingsBlock.write(new JdbcParameterController.Parameter[0], macros.getMacros());
		assertEquals("select 1\nselect 2\n", SettingsBlock.read("select 1\n"+block+"select 2\n").sql);
	}

	@Test
	public void windowsLineEndings() {
		MacroController macros = new MacroController();
		macros.addMacro("a", "b");
		String file = "select 1\n\n"+SettingsBlock.write(new JdbcParameterController.Parameter[0], macros.getMacros());
		SettingsBlock.Saved saved = SettingsBlock.read(file.replace("\n", "\r\n"));
		assertEquals("select 1\r\n", saved.sql);
		assertArrayEquals(new String[] {"a", "b"}, saved.replace.get(0));
	}

	@Test
	public void aFileWithoutABlock() {
		assertNull(SettingsBlock.read("select 1\n-- PaReMeTeRs --\n--String~a\n"));
		assertNull(SettingsBlock.read("/* a comment */\n"));
	}

	@Test(expected = RuntimeException.class)
	public void aDamagedBlockIsReported() {
		SettingsBlock.read("select 1\n/* parley-sql\n{\"parameters\":[\n*/\n");
	}
}
