package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CsvTest {

	@Test
	public void plainValuesAreNotQuoted() {
		assertEquals("abc", Csv.field("abc"));
		assertEquals("12.5", Csv.field(Double.valueOf(12.5)));
	}

	@Test
	public void valuesThatWouldBreakTheLineAreQuoted() {
		assertEquals("\"a,b\"", Csv.field("a,b"));
		assertEquals("\"a\nb\"", Csv.field("a\nb"));
		assertEquals("\"a\rb\"", Csv.field("a\rb"));
	}

	@Test
	public void quotesAreDoubled() {
		assertEquals("\"6\"\" pipe\"", Csv.field("6\" pipe"));
		assertEquals("\"\"\"x\"\", y\"", Csv.field("\"x\", y"));
	}

	@Test
	public void binaryIsWrittenInHex() {
		assertEquals("\\x0001abff", Csv.field(new byte[] {0, 1, (byte)0xab, (byte)0xff}));
		assertEquals("\\x", Csv.field(new byte[0]));
	}

	@Test
	public void nullAndEmptyStayDifferent() {
		assertEquals("", Csv.field(null));
		assertEquals("\"\"", Csv.field(""));
	}
}
