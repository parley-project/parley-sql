package us.bringardner.parley.sql;

import java.util.regex.Matcher;

/**
 * The plot statement of a chart, normally written in a comment, and the SQL to
 * run beside it. A comment is left where it is: taking it out used to take the
 * SQL on the same line with it.
 */
class PlotStatement {

	/** The parts of the statement (see ParleySqlApplication.plotPattern), or null. */
	final Matcher matcher;
	/** What is to be run. */
	final String sql;

	private PlotStatement(Matcher matcher, String sql) {
		this.matcher = matcher;
		this.sql = sql;
	}

	static PlotStatement find(String sql) {
		int idx = 0;
		while( idx < sql.length() ) {
			if( SqlScanner.commentStarts(sql, idx, true) ) {
				int end = SqlScanner.commentEnd(sql, idx);
				boolean block = sql.startsWith("/*", idx);
				int from = idx + (sql.charAt(idx) == '#' ? 1 : 2);
				int to = block && sql.startsWith("*/", end-2) && end-2 >= from ? end-2 : end;
				Matcher matcher = ParleySqlApplication.plotPattern.matcher(sql.substring(from, to));
				if( matcher.find() ) {
					return new PlotStatement(matcher, sql);
				}
				idx = end;
			} else if( sql.regionMatches(idx, "plot", 0, 4) && startsLine(sql, idx) ) {
				// written without a comment: it isn't SQL, so it has to come out
				Matcher matcher = ParleySqlApplication.plotPattern.matcher(sql).region(idx, sql.length());
				if( matcher.lookingAt() ) {
					return new PlotStatement(matcher, without(sql, idx, matcher.end(1)));
				}
				idx++;
			} else {
				idx = SqlScanner.skipQuoted(sql, idx);
			}
		}
		return new PlotStatement(null, sql);
	}

	private static boolean startsLine(String sql, int idx) {
		return sql.substring(sql.lastIndexOf('\n', idx)+1, idx).isBlank();
	}

	/** The SQL without the statement, and without a ; that only ended it. */
	private static String without(String sql, int start, int end) {
		int lineEnd = sql.indexOf('\n', end);
		if( lineEnd < 0 ) {
			lineEnd = sql.length();
		}
		if( sql.substring(end, lineEnd).trim().equals(";") ) {
			end = lineEnd;
		}
		return sql.substring(0, start) + sql.substring(end);
	}
}
