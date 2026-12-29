package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PreferencesTest {

	@Test
	public void valuesReadBackAsTheyWere() {
		for(String value : new String[] {"select `id`\nfrom t", "a`b", "one\ntwo", "c:\\new", "~", ""}) {
			String written = Preferences.encode(value);
			assertEquals(-1, written.indexOf('\n'));
			assertEquals(value, Preferences.decode(written));
		}
		assertEquals("c:\\new", Preferences.encode("c:\\new"));
		// written the old way
		assertEquals("one\ntwo", Preferences.decode("one`two"));
	}

	@Test
	public void findsTheSettingsFilesJdbcToolWrote() {
		assertEquals("com.jdbctool.JdbcToolApplication",
				Preferences.oldName("us.bringardner.parley.sql.ParleySqlApplication"));
		assertEquals("class com.jdbctool.library.LibraryControlPanel_mail",
				Preferences.oldName("class us.bringardner.parley.sql.library.LibraryControlPanel_mail"));
		assertEquals("Library_mail", Preferences.oldName("Library_mail"));
	}

}
