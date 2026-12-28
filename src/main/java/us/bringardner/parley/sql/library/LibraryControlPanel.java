package us.bringardner.parley.sql.library;

import us.bringardner.parley.sql.FileDialogs;
import us.bringardner.parley.files.FileSource;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

import us.bringardner.parley.sql.Preferences;

public class LibraryControlPanel extends JPanel {

	private static final System.Logger LOG = System.getLogger(LibraryControlPanel.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private List<LibraryPanel> libraries = new ArrayList<>();
	private Preferences prefs;
	private FileSource dir;

	private JTabbedPane tabbedPane;

	private String profileName;
	
	/**
	 * Create the panel.
	 */
	public LibraryControlPanel(String profileName) {
		this.profileName = profileName;
		
		setLayout(new BorderLayout(0, 0));
		
		JPanel northPanel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) northPanel.getLayout();
		flowLayout.setAlignment(FlowLayout.LEFT);
		add(northPanel, BorderLayout.NORTH);
		
		JButton btnOpenLibrary = new JButton("Open Library");
		btnOpenLibrary.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionOpenLibrary();
			}
		});
		northPanel.add(btnOpenLibrary);
		
		JButton btnNewLibrary = new JButton("New Library");
		btnNewLibrary.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionNewLibrary();
			}
		});
		northPanel.add(btnNewLibrary);
		
		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);
		
		tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		scrollPane.setViewportView(tabbedPane);
		postInit();
	}


	private void postInit() {
		prefs = Preferences.userNodeForPackage(getClass()+"_"+profileName);
		for(String name : prefs.getKeys()) {
			String path= prefs.get(name, null);
			try {
				openLibrary(FileSource.of(path));
			} catch (IOException e) {
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
		}
		
	}


	private void openLibrary(FileSource file) {
		try {
			if( file.exists()) {
				LibraryPanel panel = new LibraryPanel();
				panel.setFile(file);
				libraries.add(panel);
				final int index = tabbedPane.getTabCount();
				tabbedPane.addTab(file.getName(), panel);
				panel.addPropertyChangeListener(LibraryPanel.PROPERTY_NAME_CHANGED, new PropertyChangeListener() {
					@Override
					public void propertyChange(PropertyChangeEvent evt) {
						tabbedPane.setTitleAt(index, evt.getNewValue().toString());
					}
				});
			}
		} catch (IOException e) {
			LOG.log(System.Logger.Level.WARNING, e.toString(), e);
		}
	}


	protected void actionNewLibrary() {
		LibraryPanel panel = new LibraryPanel();
		libraries.add(panel);
		final int index = tabbedPane.getTabCount();
		tabbedPane.addTab("New", panel);
		panel.addPropertyChangeListener(LibraryPanel.PROPERTY_NAME_CHANGED, new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				tabbedPane.setTitleAt(index, evt.getNewValue().toString());
			}
		});
		
	}


	protected void actionOpenLibrary() {
		FileSource file = FileDialogs.open(this, null, dir);
		if( file != null ) {
			try {
				if( file.exists()) {
					openLibrary(file);
					dir = file.getParentFile();
				}
			} catch (IOException e) {
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
		}
	}

}
