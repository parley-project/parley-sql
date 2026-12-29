package us.bringardner.parley.sql;

/** Puts any text on one line of a saved file, and reads it back. */
class SavedText {

	private SavedText() {
	}

	/** True if the text can't be written on a line as it is. */
	static boolean hasLineBreak(String text) {
		return text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0;
	}

	/** Line breaks become \n and \r, ~ becomes \t and a backslash is doubled. */
	static String escape(String text) {
		return text.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("~", "\\t");
	}

	static String unescape(String text) {
		StringBuilder ret = new StringBuilder(text.length());
		for (int idx = 0; idx < text.length(); idx++) {
			char ch = text.charAt(idx);
			if( ch == '\\' && idx+1 < text.length() ) {
				ch = text.charAt(++idx);
				ch = ch == 'n' ? '\n' : ch == 'r' ? '\r' : ch == 't' ? '~' : ch;
			}
			ret.append(ch);
		}
		return ret.toString();
	}
}
