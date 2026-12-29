package us.bringardner.parley.sql;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;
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

	/**
	 * Replaces what the pattern finds with the value as it was typed. Only $1
	 * and ${name}, where the pattern has that group, stand for what was found.
	 */
	static String replace(Pattern pattern, String sql, String value) {
		Matcher matcher = pattern.matcher(sql);
		return matcher.replaceAll(replacement(pattern, matcher.groupCount(), value));
	}

	private static String replacement(Pattern pattern, int groups, String value) {
		StringBuilder ret = new StringBuilder(value.length());
		for (int idx = 0; idx < value.length(); idx++) {
			char ch = value.charAt(idx);
			if( ch == '\\' || (ch == '$' && !isGroup(pattern, groups, value.substring(idx+1)))) {
				ret.append('\\');
			}
			ret.append(ch);
		}
		return ret.toString();
	}

	private static boolean isGroup(Pattern pattern, int groups, String after) {
		if( after.isEmpty()) {
			return false;
		}
		if( after.charAt(0) >= '0' && after.charAt(0) <= '9' ) {
			return after.charAt(0)-'0' <= groups;
		}
		int close = after.indexOf('}');
		return after.charAt(0) == '{' && close > 1 && pattern.pattern().contains("(?<"+after.substring(1, close)+">");
	}

	static String include(String sql, Source source) throws IOException {
		return include(sql, source, new LinkedHashSet<>());
	}

	/** @param open the names being included now, outermost first */
	private static String include(String sql, Source source, Set<String> open) throws IOException {
		int start;
		while( (start = nextInclude(sql)) >= 0 ) {
			int end = sql.indexOf(')', start);
			if( end < 0 ) {
				throw new IOException("Could not find ')' at end of iinclude");
			}
			String name = sql.substring(start+INCLUDE.length(), end);
			// it would go on for ever
			if( !open.add(name) ) {
				throw new IOException("--Include goes round in a circle: "+String.join(" -> ", open)+" -> "+name);
			}
			String data = include(source.read(name), source, open);
			open.remove(name);
			// don't join the included text to a word in front of it
			boolean joined = start > 0 && !Character.isWhitespace(sql.charAt(start-1));
			sql = sql.substring(0, start) + (joined ? " " : "") + data + sql.substring(end+1);
		}
		return sql;
	}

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
