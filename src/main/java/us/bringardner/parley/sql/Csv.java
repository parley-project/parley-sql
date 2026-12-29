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
		if( value instanceof byte[] ) {
			// binary, written the way PostgreSQL shows it
			StringBuilder hex = new StringBuilder("\\x");
			for (byte b : (byte[]) value) {
				hex.append(Character.forDigit((b >> 4) & 0xf, 16)).append(Character.forDigit(b & 0xf, 16));
			}
			return hex.toString();
		}
		String str = value.toString();
		if( str.isEmpty() || str.indexOf(',') >= 0 || str.indexOf('"') >= 0
				|| str.indexOf('\n') >= 0 || str.indexOf('\r') >= 0 ) {
			return '"' + str.replace("\"", "\"\"") + '"';
		}
		return str;
	}
}
