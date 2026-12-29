package us.bringardner.parley.sql;

import java.awt.Component;
import java.awt.Point;
import java.awt.dnd.DragSource;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** Right-click menus, which on a Mac are also asked for with Control-click. */
public class Popups {

	private Popups() {
	}

	/**
	 * Shows a menu on whatever the system takes to ask for one.  It waits for the button to come
	 * up, so that a drag that starts the same way (Control-drag from the tree) is still a drag.
	 */
	public static void onMenuClick(Component component, Consumer<MouseEvent> show) {
		component.addMouseListener(new MouseAdapter() {
			private Point start;
			private boolean asked;

			@Override
			public void mousePressed(MouseEvent e) {
				start = e.getPoint();
				// a Mac says so on the press, Windows on the release
				asked = e.isPopupTrigger();
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if( start != null && (asked || e.isPopupTrigger())
						&& start.distance(e.getPoint()) <= DragSource.getDragThreshold()) {
					show.accept(e);
				}
				start = null;
			}
		});
	}
}
