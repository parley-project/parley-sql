package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import org.junit.Test;

public class PopupsTest {

	private final JPanel panel = new JPanel();

	private void mouse(int id, int x, boolean popupTrigger) {
		panel.dispatchEvent(new MouseEvent(panel, id, 0, 0, x, 5, 1, popupTrigger, MouseEvent.BUTTON1));
	}

	@Test
	public void menuForAClickThatAsksForItAndNotForADrag() {
		List<MouseEvent> shown = new ArrayList<>();
		Popups.onMenuClick(panel, shown::add);
		// an ordinary click
		mouse(MouseEvent.MOUSE_PRESSED, 5, false);
		mouse(MouseEvent.MOUSE_RELEASED, 5, false);
		assertEquals(0, shown.size());
		// a Mac asks on the press, Windows on the release
		mouse(MouseEvent.MOUSE_PRESSED, 5, true);
		mouse(MouseEvent.MOUSE_RELEASED, 5, false);
		mouse(MouseEvent.MOUSE_PRESSED, 5, false);
		mouse(MouseEvent.MOUSE_RELEASED, 5, true);
		assertEquals(2, shown.size());
		// a Control-drag
		mouse(MouseEvent.MOUSE_PRESSED, 5, true);
		mouse(MouseEvent.MOUSE_RELEASED, 200, false);
		assertEquals(2, shown.size());
	}
}
