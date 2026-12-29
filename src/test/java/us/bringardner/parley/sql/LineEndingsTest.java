package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import us.bringardner.parley.files.FileSource;

public class LineEndingsTest {

	@Rule
	public TemporaryFolder temp = new TemporaryFolder();

	private boolean isWindows(String text) throws IOException {
		File file = temp.newFile();
		Files.writeString(file.toPath(), text);
		return LineEndings.isWindows(FileSource.of(file.getAbsolutePath()));
	}

	@Test
	public void theFirstLineDecides() throws IOException {
		assertTrue(isWindows("a\r\nb\r\n"));
		assertFalse(isWindows("a\nb\r\n"));
		assertFalse(isWindows("a"));
		assertFalse(isWindows(""));
	}

	@Test
	public void appliedWithoutDoubling() {
		assertEquals("a\r\nb\r\n", LineEndings.apply("a\nb\r\n", true));
		assertEquals("a\nb", LineEndings.apply("a\nb", false));
	}
}
