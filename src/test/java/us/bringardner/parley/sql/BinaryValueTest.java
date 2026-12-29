package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import java.sql.SQLException;

import javax.sql.rowset.serial.SerialBlob;

import org.junit.Test;

public class BinaryValueTest {

	@Test
	public void asTextItIsAllOfItInHex() throws SQLException {
		assertEquals("\\x0001abff", Csv.field(BinaryValue.of(new byte[] {0, 1, (byte)0xab, (byte)0xff})));
		assertEquals("\\x", Csv.field(BinaryValue.of(new byte[0])));
		assertEquals("\\x0102", BinaryValue.of(new SerialBlob(new byte[] {1, 2})).toString());
		assertEquals("text", BinaryValue.of("text"));
		assertEquals(null, BinaryValue.of(null));
	}

	@Test
	public void longValuesAreShortenedOnScreen() {
		assertEquals("\\x00000000000000000000000000000000", new BinaryValue(new byte[16]).preview());
		assertEquals("\\x000000000000\u2026 (17 bytes)", new BinaryValue(new byte[17]).preview());
		assertEquals("\\x000000000000\u2026 (12.0 KB)", new BinaryValue(new byte[12*1024]).preview());
		assertEquals("\\x000000000000\u2026 (2.0 MB)", new BinaryValue(new byte[2*1024*1024]).preview());
	}
}
