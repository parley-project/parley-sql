package us.bringardner.parley.sql.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTextField;

import org.junit.Test;

import us.bringardner.parley.files.FileSource;

public class LibraryPanelTest {

	private static void fields(Container parent, List<JTextField> found) {
		for (Component component : parent.getComponents()) {
			if( component instanceof JTextField ) {
				found.add((JTextField)component);
			} else if( component instanceof Container ) {
				fields((Container)component, found);
			}
		}
	}

	@Test
	public void aFailedWriteIsNotTakenForSaved() {
		OutputStream full = new OutputStream() {
			@Override
			public void write(int b) throws IOException {
				throw new IOException("disk full");
			}
		};
		assertThrows(IOException.class, () -> LibraryPanel.write("text", full));
	}

	@Test
	public void typingThatHasNotLeftItsFieldIsAChange() throws Exception {
		// the editor needs a screen
		assumeFalse(GraphicsEnvironment.isHeadless());
		File file = File.createTempFile("library", ".vm");
		file.deleteOnExit();
		// not laid out the way it is saved
		Files.writeString(file.toPath(), "## header\n\n##d**\n#macro(one $a  $b)x#end\n");
		LibraryPanel panel = new LibraryPanel();
		panel.setFile(FileSource.of(file.getAbsolutePath()));
		assertFalse(panel.hasChanged());

		List<JTextField> found = new ArrayList<>();
		fields(panel, found);
		JTextField name = found.stream().filter(f -> f.getText().equals("one")).findFirst().get();
		name.setText("uno");
		assertTrue(panel.hasChanged());

		panel.actionSave();
		assertFalse(panel.hasChanged());
		assertTrue(Files.readString(file.toPath()).startsWith("## header\n##d**\n#macro( uno $a $b )x#end"));

		name.setText("");
		assertTrue(panel.hasChanged());
		assertEquals("A macro has no name, so it can't be saved.", panel.unsavedMessage());
	}
}
