package us.bringardner.parley.sql;

/** The blocks of an editor's text: runs of lines with a blank line between them. */
class TextBlock {

	private TextBlock() {
	}

	/**
	 * The start and end of the block the cursor is in. On a blank line it is the
	 * block above. Null if there is none.
	 */
	static int[] around(String text, int cursor) {
		int start = lineStart(text, cursor);
		while( isBlankLine(text, start) ) {
			if( start == 0 ) {
				return null;
			}
			start = lineStart(text, start-1);
		}
		int end = lineEnd(text, start);
		while( start > 0 && !isBlankLine(text, lineStart(text, start-1)) ) {
			start = lineStart(text, start-1);
		}
		while( end < text.length() && !isBlankLine(text, end+1) ) {
			end = lineEnd(text, end+1);
		}
		return new int[] {start, end};
	}

	private static int lineStart(String text, int pos) {
		return pos == 0 ? 0 : text.lastIndexOf('\n', pos-1)+1;
	}

	private static int lineEnd(String text, int pos) {
		int end = text.indexOf('\n', pos);
		return end < 0 ? text.length() : end;
	}

	private static boolean isBlankLine(String text, int start) {
		return text.substring(start, lineEnd(text, start)).isBlank();
	}
}
