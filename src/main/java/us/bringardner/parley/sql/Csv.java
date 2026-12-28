package us.bringardner.parley.sql;

/**
 * Formats values for a CSV file, as RFC 4180 describes.
 */
public class Csv {

	private Csv() {
	}

	/**
	 * One field of a line.  It is quoted only if it has to be: when it holds a comma,
	 * a quote or a line break.  A quote inside it is written twice.
	 * A null is an empty field, and an empty string is "", so the two stay different.
	 */
	public static String field(Object value) {
		if( value == null ) {
			return "";
		}
		String str = value.toString();
		if( str.isEmpty() || str.indexOf(',') >= 0 || str.indexOf('"') >= 0
				|| str.indexOf('\n') >= 0 || str.indexOf('\r') >= 0 ) {
			return '"' + str.replace("\"", "\"\"") + '"';
		}
		return str;
	}
}
