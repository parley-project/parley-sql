package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import java.util.Date;

import org.junit.Test;

import us.bringardner.parley.sql.JdbcParameterController.DATA_TYPE;

public class DateFieldEditorTest {

	/** 2026-03-05 with seconds and milliseconds that must survive */
	private static final long FIRST = 1772724030456L;
	private static final long SECOND = 1815094923004L;

	@Test
	public void keepsSecondsAndMilliseconds() {
		for (DATA_TYPE type : new DATA_TYPE[] {DATA_TYPE.Date, DATA_TYPE.DateTime, DATA_TYPE.Time}) {
			DateFieldEditor editor = new DateFieldEditor();
			editor.setValue(type, new Date(FIRST));
			assertEquals(type.name(), FIRST, editor.getDate().getTime());
		}
	}

	@Test
	public void neverChangesTheValuesItWasGiven() {
		Date first = new Date(FIRST);
		DateFieldEditor editor = new DateFieldEditor();
		editor.setValue(DATA_TYPE.DateTime, first);
		editor.setValue(DATA_TYPE.DateTime, new Date(SECOND));
		assertEquals(FIRST, first.getTime());
		assertEquals(SECOND, editor.getDate().getTime());
	}

	@Test
	public void readsWhatIsTyped() throws Exception {
		DateFieldEditor editor = new DateFieldEditor();
		editor.setValue(DATA_TYPE.DateTime, new Date(FIRST));
		javax.swing.JSpinner spinner = (javax.swing.JSpinner) editor.getComponent(0);
		((javax.swing.JSpinner.DefaultEditor) spinner.getEditor()).getTextField()
				.setText("07/09/2027 01:02:03.004");
		assertEquals(new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss.SSS")
				.parse("07/09/2027 01:02:03.004"), editor.getDate());
	}
}
