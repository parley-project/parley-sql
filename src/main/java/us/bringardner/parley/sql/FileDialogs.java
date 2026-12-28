package us.bringardner.parley.sql;

import java.awt.Component;
import java.awt.Window;
import java.io.IOException;

import javax.swing.SwingUtilities;

import us.bringardner.parley.files.FileSource;
import us.bringardner.parley.files.swing.FileSourceChooserDialog;

/**
 * Parley SQL's file dialogs, on Parley's FileSourceChooserDialog.
 * Each returns the chosen file, or null if the person cancelled.
 */
public class FileDialogs {

	private FileDialogs() {
	}

	/** Choose an existing file.  selected and startIn may be null. */
	public static FileSource open(Component parent, FileSource selected, FileSource startIn) {
		FileSourceChooserDialog d = create(parent, selected, startIn);
		return result(d, d.showOpenDialog(parent));
	}

	/** Choose an existing file, listing hidden files too. */
	public static FileSource openWithHidden(Component parent, FileSource selected, FileSource startIn) {
		FileSourceChooserDialog d = create(parent, selected, startIn);
		d.setShowHiddenFiles(true);
		return result(d, d.showOpenDialog(parent));
	}

	/** Choose a file to write.  It may not exist yet. */
	public static FileSource save(Component parent, FileSource selected, FileSource startIn) {
		FileSourceChooserDialog d = create(parent, selected, startIn);
		return result(d, d.showSaveDialog(parent));
	}

	/** Choose a folder. */
	public static FileSource folder(Component parent, FileSource startIn) {
		FileSourceChooserDialog d = create(parent, null, startIn);
		d.setFileSelectionMode(FileSourceChooserDialog.DIRECTORIES_ONLY);
		return result(d, d.showDialog(parent, "Select"));
	}

	private static FileSourceChooserDialog create(Component parent, FileSource selected, FileSource startIn) {
		Window owner = parent == null ? null
				: parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
		FileSourceChooserDialog d = new FileSourceChooserDialog(owner);
		d.setShowExtention(true);
		try {
			if( startIn == null || !startIn.exists()) {
				startIn = FileSource.of(System.getProperty("user.home"));
			}
			d.setCurrentDirectory(startIn);
			if( selected != null && selected.getParentFile() != null && selected.getParentFile().exists()) {
				d.setSelectedFile(selected);
			}
		} catch (IOException e) {
			// the dialog opens in its own default folder
		}
		return d;
	}

	private static FileSource result(FileSourceChooserDialog d, int answer) {
		FileSource ret = answer == FileSourceChooserDialog.APPROVE_OPTION ? d.getSelectedFile() : null;
		d.dispose();
		return ret;
	}
}
