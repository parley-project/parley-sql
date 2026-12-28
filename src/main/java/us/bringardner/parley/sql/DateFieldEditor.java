package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.IllegalComponentStateException;
import java.awt.Point;
import java.text.ParseException;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

import us.bringardner.parley.sql.JdbcParameterController.DATA_TYPE;
import us.bringardner.swing.datetime.DateAndTimeDialog;
import us.bringardner.swing.datetime.DateDialog;

/**
 * The table cell editor for a Date, DateTime or Time parameter: a spinner to type
 * in and a button that opens a picker.  The value keeps its seconds and
 * milliseconds, and the Date that is passed in is never changed.
 */
class DateFieldEditor extends JPanel {

	private static final long serialVersionUID = 1L;

	private final JSpinner spinner = new JSpinner(new SpinnerDateModel());
	private final JButton pick = new JButton("...");
	private DATA_TYPE type = DATA_TYPE.DateTime;

	DateFieldEditor() {
		super(new BorderLayout());
		add(spinner, BorderLayout.CENTER);
		pick.setToolTipText("Pick from a calendar or clock");
		pick.setPreferredSize(new Dimension(24, 23));
		pick.addActionListener(e -> pick());
		add(pick, BorderLayout.EAST);
	}

	void setValue(DATA_TYPE type, Date value) {
		this.type = type;
		spinner.setValue(new Date(value.getTime()));
		spinner.setEditor(new JSpinner.DateEditor(spinner, pattern(type)));
	}

	/** A new Date each time, including what is being typed if it can be read. */
	Date getDate() {
		// Reading the text again drops what it doesn't show (the time of a Date, the
		// date of a Time), so only do it when something else has been typed.
		JSpinner.DateEditor editor = (JSpinner.DateEditor) spinner.getEditor();
		String typed = editor.getTextField().getText();
		if (!typed.equals(editor.getFormat().format(spinner.getValue()))) {
			try {
				spinner.commitEdit();
			} catch (ParseException e) {
				// keep the last value that could be read
			}
		}
		return new Date(((Date) spinner.getValue()).getTime());
	}

	static String pattern(DATA_TYPE type) {
		switch (type) {
		case Date: return "MM/dd/yyyy";
		case Time: return "HH:mm:ss.SSS";
		default: return "MM/dd/yyyy HH:mm:ss.SSS";
		}
	}

	private void pick() {
		Point location = null;
		try {
			location = getLocationOnScreen();
		} catch (IllegalComponentStateException e) {
			// not showing: the dialog picks its own place
		}
		Date value = getDate();
		Date chosen;
		if (type == DATA_TYPE.Date) {
			DateDialog dialog = new DateDialog();
			dialog.setTitle("Select Date");
			if (location != null) {
				dialog.setLocation(location);
			}
			chosen = dialog.showDialog(value, "");
		} else {
			DateAndTimeDialog dialog = new DateAndTimeDialog();
			dialog.setTitle(type == DATA_TYPE.Time ? "Select Time" : "Select Date and Time");
			dialog.setShowDate(type != DATA_TYPE.Time);
			dialog.setEditSecond(true);
			dialog.setEditMilliSecond(true);
			dialog.pack();
			if (location != null) {
				dialog.setLocation(location);
			}
			chosen = dialog.showDialog(value, "");
		}
		if (chosen != null) {
			spinner.setValue(new Date(chosen.getTime()));
		}
	}
}
