package us.bringardner.parley.sql;

/**
 * Counts the parameter placeholders in a SQL statement: each ? that is not inside
 * a quoted string, a quoted identifier or a comment.
 */
public class SqlPlaceholders {

	private SqlPlaceholders() {
	}

	/**
	 * @param sql the statement
	 * @param mySql true for MySQL and MariaDB, which also allow backslash escapes
	 *        inside quotes and comments starting with #
	 */
	public static int count(String sql, boolean mySql) {
		return count(sql, mySql, false);
	}

	/** @param postgres ?? is an operator, not two parameters */
	public static int count(String sql, boolean mySql, boolean postgres) {
		int count = 0;
		int length = sql.length();
		for (int idx = 0; idx < length; idx++) {
			char ch = sql.charAt(idx);
			if( ch == '?' ) {
				if( postgres && sql.startsWith("??", idx) ) {
					// how pgjdbc is told that a ? is an operator
					idx++;
				} else {
					count++;
				}
			} else if( ch == '\'' || ch == '"' || ch == '`' ) {
				// a doubled quote simply ends one quoted run and starts the next
				for (idx++; idx < length && sql.charAt(idx) != ch; idx++) {
					if( mySql && sql.charAt(idx) == '\\' ) {
						idx++;
					}
				}
			} else if( sql.startsWith("--", idx) || (mySql && ch == '#') ) {
				while( idx < length && sql.charAt(idx) != '\n' ) {
					idx++;
				}
			} else if( sql.startsWith("/*", idx) ) {
				int end = sql.indexOf("*/", idx+2);
				idx = end < 0 ? length : end+1;
			}
		}
		return count;
	}
}
