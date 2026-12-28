package us.bringardner.parley.sql;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.github.vertical_blank.sqlformatter.SqlFormatter;
import com.github.vertical_blank.sqlformatter.languages.Dialect;

/**
 * Lays SQL out with each clause on its own line.  The result differs from what was given
 * only in its white space; when that can't be done safely, or the SQL uses macros, only
 * the indentation inside brackets is changed (see {@link FormatSQL}).
 */
public class FullFormatSQL {

	/** A Velocity directive or macro call, which the formatter would break up. */
	private static final Pattern VELOCITY = Pattern.compile(
			"#(set|if|elseif|else|foreach|macro|end|stop|break|evaluate|define|parse|include)\\b"
			+ "|#\\{?[A-Za-z_]\\w*\\}?\\(");

	/** The pieces that have to come through unchanged. */
	private static final Pattern TOKEN = Pattern.compile(
			"(?:--|#)[^\\r\\n]*"                             // comment to the end of the line
			+ "|/\\*(?s:.*?)(?:\\*/|$)"                      // block comment
			+ "|[NnXxBbQq]?'(?:''|\\\\(?s:.)|[^'\\\\])*'?"   // text
			+ "|\"(?:\\\\(?s:.)|[^\"\\\\])*\"?"
			+ "|`[^`]*`?"
			+ "|\\[[^\\]\\r\\n]*\\]"                         // [quoted name]
			+ "|\\$!?\\{[^}\\r\\n]*\\}"                      // ${variable}
			+ "|::|:="
			+ "|\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?(?![\\p{L}\\p{N}_])"
			+ "|(?:\\$!?|:|@)?[\\p{L}\\p{N}_]+"              // word, $variable or :parameter
			+ "|->>|->|<=>|<>|<=|>=|!=|\\|\\||&&|<<|>>"
			+ "|\\S");

	private static final String HOLDER = "__jt";

	public static String format(String sql) {
		if( VELOCITY.matcher(sql).find() || sql.contains(HOLDER)) {
			return FormatSQL.format(sql);
		}

		// swap what the formatter would split apart for plain words
		List<String> held = new ArrayList<>();
		StringBuilder safe = new StringBuilder();
		Matcher m = TOKEN.matcher(sql);
		int last = 0;
		while( m.find()) {
			String token = m.group();
			if( isSplitByFormatter(token)) {
				safe.append(sql, last, m.start()).append(HOLDER).append(held.size()).append("__");
				held.add(token);
				last = m.end();
			}
		}
		safe.append(sql.substring(last));

		String ret;
		try {
			ret = SqlFormatter.of(Dialect.MySql).format(safe.toString());
		} catch (RuntimeException e) {
			return FormatSQL.format(sql);
		}
		for(int idx = held.size()-1; idx >= 0; idx-- ) {
			ret = ret.replace(HOLDER+idx+"__", held.get(idx));
		}

		// a formatter that changed anything but white space could change what the SQL does
		return tokens(sql).equals(tokens(ret)) ? ret : FormatSQL.format(sql);
	}

	private static boolean isSplitByFormatter(String token) {
		if( token.length() < 2 ) {
			return false;
		}
		char first = token.charAt(0);
		// $variable, :parameter, the :: cast and N'text'
		return first == '$' || first == ':' && !token.equals(":=")
				|| first != '\'' && token.charAt(1) == '\'';
	}

	private static List<String> tokens(String sql) {
		List<String> ret = new ArrayList<>();
		Matcher m = TOKEN.matcher(sql);
		while( m.find()) {
			ret.add(m.group().stripTrailing());
		}
		return ret;
	}
}
