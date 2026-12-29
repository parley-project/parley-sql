package us.bringardner.parley.sql;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The --Include() lines and the replacements applied to a statement before it runs. */
class SqlExpander {

	static final String INCLUDE = "--Include(";

	/** Reads the text of an included file. */
	interface Source {
		String read(String name) throws IOException;
	}

	private SqlExpander() {
	}

	static String include(String sql, Source source) throws IOException {
		int start;
		while( (start = nextInclude(sql)) >= 0 ) {
			int end = sql.indexOf(')', start);
			if( end < 0 ) {
				throw new IOException("Could not find ')' at end of iinclude");
			}
			String data = source.read(sql.substring(start+INCLUDE.length(), end));
			// don't join the included text to a word in front of it
			boolean joined = start > 0 && !Character.isWhitespace(sql.charAt(start-1));
			sql = sql.substring(0, start) + (joined ? " " : "") + data + sql.substring(end+1);
		}
		return sql;
	}

	/** The next --Include( that isn't itself commented out, or -1. */
	private static int nextInclude(String sql) {
		int idx = 0;
		while( idx < sql.length() ) {
			if( sql.startsWith(INCLUDE, idx) ) {
				return idx;
			}
			idx = SqlScanner.commentStarts(sql, idx, false)
					? SqlScanner.commentEnd(sql, idx) : SqlScanner.skipQuoted(sql, idx);
		}
		return -1;
	}
}
