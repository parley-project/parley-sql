package us.bringardner.parley.sql;

import java.io.IOException;

import us.bringardner.parley.files.FileSource;
import us.bringardner.parley.files.swing.RecentFileMenu;

/** The File menu's "Open Recent" menu, on Parley's RecentFileMenu. */
public class RecentMenu {

	/** Where versions before RecentFileMenu kept the list, one path to a line. */
	static final String OLD_LIST = "RecentList";

	private RecentMenu() {
	}

	/**
	 * @param node where the menu keeps its list
	 * @param old Parley SQL's own preferences, whose list is moved over the first time
	 * @param max how many files to keep, until the person changes it in the menu
	 */
	public static RecentFileMenu create(java.util.prefs.Preferences node, Preferences old, int max) throws IOException {
		RecentFileMenu menu = new RecentFileMenu(node);
		menu.setText("Open Recent");
		if( node.get(RecentFileMenu.PREF_MAX_FILES, null) == null ) {
			menu.setMaxFiles(max);
		}
		String list = old.get(OLD_LIST, null);
		if( list != null ) {
			String[] names = list.split("\n");
			// oldest first: each one added goes to the top
			for (int idx = names.length-1; idx >= 0; idx--) {
				if( !names[idx].isEmpty()) {
					FileSource file = FileSource.of(names[idx]);
					if( file.exists()) {
						menu.addRecent(file);
					}
				}
			}
			old.put(OLD_LIST, null);
			old.write();
		}
		return menu;
	}
}
