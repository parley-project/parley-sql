package us.bringardner.parley.sql;

/**
 * Finds the comments and quoted text in a statement, so that words inside them
 * aren't mistaken for SQL and the other way round.
 */
class SqlScanner {

	private SqlScanner() {
	}

	/** True if a comment starts at idx. # comments are MySQL's. */
	static boolean commentStarts(String sql, int idx, boolean hash) {
		return sql.startsWith("--", idx) || sql.startsWith("/*", idx) || (hash && sql.charAt(idx) == '#');
	}

	/** The index after the comment that starts at idx. */
	static int commentEnd(String sql, int idx) {
		if( sql.startsWith("/*", idx) ) {
			int end = sql.indexOf("*/", idx+2);
			return end < 0 ? sql.length() : end+2;
		}
		int end = sql.indexOf('\n', idx);
		return end < 0 ? sql.length() : end;
	}

	/**
	 * The index after the quoted text that starts at idx, or idx+1 if there is no
	 * quote there. A quote that isn't closed on its own line is an ordinary
	 * character: it may be an apostrophe in text that isn't SQL.
	 */
	static int skipQuoted(String sql, int idx) {
		char quote = sql.charAt(idx);
		if( quote == '\'' || quote == '"' || quote == '`' ) {
			for (int end = idx+1; end < sql.length() && sql.charAt(end) != '\n'; end++) {
				if( sql.charAt(end) == quote ) {
					return end+1;
				}
			}
		}
		return idx+1;
	}
}
