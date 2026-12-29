package us.bringardner.parley.sql;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

import us.bringardner.parley.files.FileSource;

/** Files are edited with \n line breaks; one that had Windows line endings is saved with them again. */
public class LineEndings {

	private LineEndings() {
	}

	/** true if the first line of the file ends the Windows way */
	public static boolean isWindows(FileSource file) throws IOException {
		try (InputStream in = new BufferedInputStream(file.getInputStream())) {
			int before = -1;
			for(int ch = in.read(); ch >= 0; ch = in.read()) {
				if( ch == '\n' ) {
					return before == '\r';
				}
				before = ch;
			}
		}
		return false;
	}

	public static String apply(String text, boolean windows) {
		return windows ? text.replace("\r\n", "\n").replace("\n", "\r\n") : text;
	}
}
