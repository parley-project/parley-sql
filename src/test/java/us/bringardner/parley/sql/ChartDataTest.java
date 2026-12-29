package us.bringardner.parley.sql;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.sql.Types;

import org.junit.Test;

public class ChartDataTest {

	private static ChartData data() {
		return new ChartData(new String[] {"month", "total", "day"}, new String[] {"month", "amount", "day"},
				new int[] {Types.INTEGER, Types.NUMERIC, Types.DATE}, new String[] {"INTEGER", "NUMERIC", "DATE"});
	}

	@Test
	public void findsAColumnByItsNewName() {
		ChartData data = data();
		assertEquals(2, data.find("total"));
		assertEquals(2, data.find("amount"));
		assertEquals(-1, data.find("nothing"));
	}

	@Test
	public void givesNumbers() throws SQLException {
		ChartData data = data();
		Object[] row = {null, 3, new java.math.BigDecimal("12.50"), "2026-12-29"};
		assertEquals(3, data.getNumber(row, 1), 0);
		assertEquals(12.5, data.getNumber(row, 2), 0);
		assertEquals(java.sql.Date.valueOf("2026-12-29").getTime(), data.getNumber(row, 3), 0);
	}

	@Test(expected = SQLException.class)
	public void textIsNotANumber() throws SQLException {
		data().getNumber(new Object[] {null, "March", null, null}, 1);
	}

	@Test
	public void knowsWhenThereIsOnlyAComment() {
		// what is left of a chart comment once its plot lines are taken out
		assertTrue(ParleySqlApplication.hasNoSql("/*\n\n*/"));
		assertTrue(ParleySqlApplication.hasNoSql("-- a chart\n  \n/* and\nanother */"));
		assertFalse(ParleySqlApplication.hasNoSql("/*\n*/\nselect 1"));
		assertFalse(ParleySqlApplication.hasNoSql("select '/*' from t"));
	}

	@Test
	public void anEmptyValueIsNotZero() {
		ChartData data = data();
		Object[] row = {null, null, 0, null};
		assertFalse(data.hasValue(row, 1));
		assertTrue(data.hasValue(row, 2));
		assertThrows(SQLException.class, () -> data.getNumber(row, 1));
	}
}
