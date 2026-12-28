package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PreferencesTest {

	@Test
	public void findsTheSettingsFilesJdbcToolWrote() {
		assertEquals("com.jdbctool.JdbcToolApplication",
				Preferences.oldName("us.bringardner.parley.sql.ParleySqlApplication"));
		assertEquals("class com.jdbctool.library.LibraryControlPanel_mail",
				Preferences.oldName("class us.bringardner.parley.sql.library.LibraryControlPanel_mail"));
		assertEquals("Library_mail", Preferences.oldName("Library_mail"));
	}

}
