package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.math.BigDecimal;

import org.junit.Test;

/** The types the parameters have when they are given to the statement. */
public class JdbcParameterControllerTest {

	private static Object sent(String type, String value) {
		JdbcParameterController controller = new JdbcParameterController();
		controller.addParameter(type, value);
		return controller.getParameters()[0].getValue();
	}

	@Test
	public void decimalKeepsEveryDigit() {
		assertEquals(new BigDecimal("12345678901234567.89"), sent("Decimal", "12345678901234567.89"));
		assertEquals(new BigDecimal("0.10"), sent("Decimal", " 0.10 "));
	}

	@Test
	public void savedDecimalReadsAsItWasTyped() {
		JdbcParameterController controller = new JdbcParameterController();
		controller.addParameter("Decimal~0.0000001");
		assertEquals("Decimal~0.0000001", controller.getParameters()[0].toString());
	}

	@Test
	public void textBecomesTheChosenNumberType() {
		JdbcParameterController controller = new JdbcParameterController();
		controller.addParameter("String", "42");
		controller.addParameter("String", "4.50");
		JdbcParameterController.Parameter[] first = controller.getParameters();
		assertEquals("42", first[0].getValue());
		controller.list.get(0).setType(JdbcParameterController.DATA_TYPE.Long);
		controller.list.get(1).setType(JdbcParameterController.DATA_TYPE.Decimal);
		JdbcParameterController.Parameter[] then = controller.getParameters();
		assertEquals(Long.valueOf(42), then[0].getValue());
		assertEquals(new BigDecimal("4.50"), then[1].getValue());
	}

	@Test
	public void noValueStaysNull() {
		assertNull(sent("Decimal", null));
		assertNull(sent("Long", null));
	}

	@Test
	public void mistypedNumberIsReportedAndNotReplaced() {
		for(String[] bad : new String[][] {
				{"Integer", "12,50"}, {"Integer", "3000000000"}, {"Long", "1.5"}, {"Decimal", "12,50"}}) {
			JdbcParameterController controller = new JdbcParameterController();
			controller.addParameter(bad[0], bad[1]);
			JdbcParameterController.Parameter[] params = controller.getParameters();
			assertEquals(bad[1], params[0].getValue());
			assertEquals("Parameter 1: '"+bad[1]+"' is not a valid "+bad[0],
					JdbcParameterController.problem(params, 1));
			// saved as typed
			assertEquals(bad[0]+"~"+bad[1], params[0].toString());
		}
	}

	@Test
	public void goodAndUnusedParametersAreNotReported() {
		JdbcParameterController controller = new JdbcParameterController();
		controller.addParameter("Integer", "7");
		controller.addParameter("Decimal", "x");
		assertNull(JdbcParameterController.problem(controller.getParameters(), 1));
		assertNull(sent("Integer", " "));
		assertNull(sent("Long", "null"));
	}

	@Test
	public void unreadableDateIsReportedAndNotReplaced() {
		for(String[] bad : new String[][] {
				{"Date", "13/45/2026", "MM/dd/yyyy"}, {"Date", "12/28/2026abc", "MM/dd/yyyy"},
				{"DateTime", "12/28/2026 03:18", "MM/dd/yyyy HH:mm:ss.SSS"}, {"Time", "25:00:00.000", "HH:mm:ss.SSS"}}) {
			JdbcParameterController controller = new JdbcParameterController();
			controller.addParameter(bad[0], bad[1]);
			JdbcParameterController.Parameter[] params = controller.getParameters();
			assertEquals(bad[1], params[0].getValue());
			assertEquals("Parameter 1: '"+bad[1]+"' is not a valid "+bad[0]+" ("+bad[2]+")",
					JdbcParameterController.problem(params, 1));
			// saved as written
			assertEquals(bad[0]+"~"+bad[1], params[0].toString());
		}
	}

	@Test
	public void noDateStaysNull() {
		for(String type : new String[] {"Date", "DateTime", "Time"}) {
			assertNull(sent(type, null));
			assertNull(sent(type, "null"));
		}
	}

	@Test
	public void datesAreSqlTypes() {
		assertEquals(java.sql.Date.class, sent("Date", "12/28/2026").getClass());
		assertEquals(java.sql.Timestamp.class, sent("DateTime", "12/28/2026 03:18:00.000").getClass());
		assertEquals(java.sql.Time.class, sent("Time", "03:18:00.000").getClass());
	}

	@Test
	public void textChangesWithTheTypeAndTheValue() {
		JdbcParameterController controller = new JdbcParameterController();
		assertEquals("", controller.asText());
		controller.addParameter("String", "42");
		String saved = controller.asText();
		assertEquals("String~42\n", saved);

		controller.list.get(0).setValue("43");
		assertEquals("String~43\n", controller.asText());
		controller.list.get(0).setValue("42");
		assertEquals(saved, controller.asText());

		controller.list.get(0).setType(JdbcParameterController.DATA_TYPE.Integer);
		assertEquals("Integer~42\n", controller.asText());
	}
}
