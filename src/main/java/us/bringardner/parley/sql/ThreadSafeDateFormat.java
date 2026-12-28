package us.bringardner.parley.sql;


import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * ThreadSafeDateFormat is exactly that, a thread safe wrapper around the 
 * SimpleDateFormat.  It implements only the format and parse functions
 * in a thread safe way.
 * 
 * @author Tony Bringardner
 *
 */
public class ThreadSafeDateFormat {

	private SimpleDateFormat format;

	public ThreadSafeDateFormat(String dateTimeFormat) {
		format = new SimpleDateFormat(dateTimeFormat);
	}

	public synchronized String format(Date date) {
		return format.format(date);
	}

	public synchronized Date parse(String dateTimeValue) throws ParseException {
		return format.parse(dateTimeValue);
	}

	/**
	 * Null unless all of the text is a real date in this format: 13/45/2026 or
	 * anything left over is not quietly turned into some other date.
	 */
	public synchronized Date parseExactly(String dateTimeValue) {
		ParsePosition position = new ParsePosition(0);
		format.setLenient(false);
		try {
			Date ret = format.parse(dateTimeValue, position);
			return position.getIndex() == dateTimeValue.length() ? ret : null;
		} finally {
			format.setLenient(true);
		}
	}

	public synchronized String pattern() {
		return format.toPattern();
	}

	public synchronized void setTimeZone(TimeZone tz) {
		format.setTimeZone(tz);
	}

}
