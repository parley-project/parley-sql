package us.bringardner.parley.sql;

import java.sql.Blob;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;

/**
 * A binary column value. As text (CSV and copy) it is all of it in hex, the way PostgreSQL
 * writes it; the results table shows preview().
 */
public class BinaryValue {

	/** values no longer than this are shown whole */
	private static final int SHOW_ALL = 16;
	private static final int PREVIEW = 6;

	private final byte[] bytes;

	public BinaryValue(byte[] bytes) {
		this.bytes = bytes;
	}

	/**
	 * A byte array or Blob as a BinaryValue; anything else as it is. A Blob is read now,
	 * while its result is still open.
	 */
	public static Object of(Object value) throws SQLException {
		if( value instanceof byte[] ) {
			return new BinaryValue((byte[]) value);
		}
		if( value instanceof Blob ) {
			Blob blob = (Blob) value;
			return new BinaryValue(blob.getBytes(1, Math.toIntExact(blob.length())));
		}
		return value;
	}

	/** The class of a column, given the one the driver names. */
	public static Class<?> columnClass(Class<?> type) {
		return type == byte[].class || Blob.class.isAssignableFrom(type) ? BinaryValue.class : type;
	}

	/** Short enough for a table cell: the start and the size of a long value. */
	public String preview() {
		if( bytes.length <= SHOW_ALL ) {
			return toString();
		}
		return hex(PREVIEW)+"\u2026 ("+size()+")";
	}

	private String size() {
		if( bytes.length < 1024 ) {
			return bytes.length+" bytes";
		}
		if( bytes.length < 1024*1024 ) {
			return String.format(Locale.ROOT, "%.1f KB", bytes.length/1024.0);
		}
		return String.format(Locale.ROOT, "%.1f MB", bytes.length/(1024.0*1024));
	}

	private String hex(int count) {
		StringBuilder ret = new StringBuilder("\\x");
		for(int idx = 0; idx < count; idx++) {
			ret.append(Character.forDigit((bytes[idx] >> 4) & 0xf, 16)).append(Character.forDigit(bytes[idx] & 0xf, 16));
		}
		return ret.toString();
	}

	@Override
	public String toString() {
		return hex(bytes.length);
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof BinaryValue && Arrays.equals(bytes, ((BinaryValue) other).bytes);
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode(bytes);
	}
}
