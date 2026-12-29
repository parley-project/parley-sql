package us.bringardner.parley.sql.library;

import us.bringardner.parley.sql.FileDialogs;
import us.bringardner.parley.files.FileSource;

import java.awt.Adjustable;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;

import us.bringardner.parley.sql.LineEndings;
import us.bringardner.parley.sql.ParleySqlApplication;

public class LibraryPanel extends JPanel {

	public static final String PROPERTY_NAME_CHANGED = "NameChanged"; 
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JCheckBox chckbxGlobal;
	private FileSource file ;
	private Library library = new Library();
	// the file had Windows line endings
	private boolean windowsLineEndings;
	private String original = "";
			
	//private List<MacroPanel> macros = new ArrayList<>();
	private JPanel detailPanel;
	private int expandedIndex=-1;
	private JScrollPane scrollPane;
	protected Rectangle expandedBounds;

	public void setFile(FileSource file) throws IOException {
		this.file = file;
		library = new Library(file.getName(), ParleySqlApplication.readFile(file));
		windowsLineEndings = LineEndings.isWindows(file);
		updateMacroUi();
		// as it would be saved, so a difference in layout alone isn't a change
		original = library.toString();
	}
	
	public Library getLibrary() {
		return library;
	}

	/** Takes in what is still only in a text field. */
	private void commitEdits() {
		for (Component component : detailPanel.getComponents()) {
			if( component instanceof MacroPanel ) {
				((MacroPanel)component).commit();
			}
		}
	}

	/** True if a macro has SQL but no name, so saving would leave it out. */
	private boolean hasUnnamed() {
		for (Macro macro : library.getMacros()) {
			String name = macro.getName();
			String value = macro.getValue();
			if( (name == null || name.isBlank()) && value != null && !value.isBlank()) {
				return true;
			}
		}
		return false;
	}

	/** What to tell the user before unsaved changes are lost. */
	public String unsavedMessage() {
		if( hasUnnamed()) {
			return "A macro has no name, so it can't be saved.";
		}
		return (file == null ? "The new library" : file.getName())+" has unsaved changes.";
	}

	public boolean hasChanged () {
		commitEdits();
		String s = library.toString();
		/*
		byte d1 [] = s.getBytes();
		byte d2 [] = original.getBytes();
		System.out.println("l1="+d1.length+" l2="+d2.length);
		for(int idx=0,sz=Math.min(d1.length, d2.length); idx < sz; idx++ ) {
			if( d1[idx] != d2[idx] ) {
				System.out.println("err "+idx+" "+((char)d1[idx])+","+((char)d2[idx]) );
			}
		}
		*/
		return !original.equals(s) || hasUnnamed();
	}
	
	private void updateMacroUi() {

		detailPanel.removeAll();
		if( library != null ) {
			List<Macro> macs = library.getMacros();
			int sz=macs.size();

			for (int idx=0; idx < sz; idx++ ) {
				final MacroPanel mp = new MacroPanel(macs.get(idx),idx);
				
				if( expandedIndex <0 || idx == expandedIndex) {
					detailPanel.add(mp);
				}
				
				final int index = idx;
				mp.addPropertyChangeListener(MacroPanel.PROPERTY_DELETE, new PropertyChangeListener() {

					@Override
					public void propertyChange(PropertyChangeEvent evt) {
						library.removeMacro(index);
						expandedIndex = -1;
						expandedBounds = null;
						updateMacroUi();
					}
				});
				mp.addPropertyChangeListener(MacroPanel.PROPERTY_MINIMIZE, new PropertyChangeListener() {

					@Override
					public void propertyChange(PropertyChangeEvent evt) {
						if( expandedIndex >=0) {
							expandedIndex = -1;
							expandedBounds = null;
							updateMacroUi();
							if( expandedBounds != null ) {
								scrollPane.scrollRectToVisible(expandedBounds);
							}
						}
					}
				});
				
				mp.addPropertyChangeListener(MacroPanel.PROPERTY_EXPAND, new PropertyChangeListener() {
					//219 + 64
					@Override
					public void propertyChange(PropertyChangeEvent evt) {
						//expandedBounds = scrollPane.getVisibleRect();
						expandedBounds = mp.getBounds();
						expandedIndex = index;
						updateMacroUi();
						scrollToP(scrollPane);
						//scrollPane.scrollRectToVisible(new Rectangle(0, 0,1,1));
					}
				});
				detailPanel.setPreferredSize(new Dimension(900, 200*sz));
			}
		}
		updateUI();
	}

	/**
	 * Create the panel.
	 */
	public LibraryPanel() {
		setLayout(new BorderLayout(0, 0));

		JPanel NorthPanel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) NorthPanel.getLayout();
		flowLayout.setAlignment(FlowLayout.LEFT);
		add(NorthPanel, BorderLayout.NORTH);

		chckbxGlobal = new JCheckBox("Global");
		chckbxGlobal.setVisible(false);
		NorthPanel.add(chckbxGlobal);

		Component horizontalStrut = Box.createHorizontalStrut(20);
		NorthPanel.add(horizontalStrut);

		JButton btnSave = new JButton("Save");
		btnSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSave();
			}
		});
		NorthPanel.add(btnSave);

		JButton btnSaveAs = new JButton("Save As");
		btnSaveAs.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSaveAs();
			}
		});
		NorthPanel.add(btnSaveAs);

		JButton btnNewMacro = new JButton("New Macro");
		btnNewMacro.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionNewMacro();
			}
		});
		NorthPanel.add(btnNewMacro);

		scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);

		detailPanel = new JPanel();
		scrollPane.setViewportView(detailPanel);
		detailPanel.setLayout(new GridLayout(0, 1, 0, 0));


	}

	protected void actionNewMacro() {
		if( library == null ) {
			library = new Library();
		}
		library.addMacro(new Macro());
		updateMacroUi();
		scrollPane.getHorizontalScrollBar().setValue(0);
		scrollPane.getVerticalScrollBar().setValue(detailPanel.getMinimumSize().height+300);
		scrollToBottom(scrollPane);
	}

	private void scrollToBottom(JScrollPane scrollPane) {
	    final JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
	    AdjustmentListener downScroller = new AdjustmentListener() {
	        @Override
	        public void adjustmentValueChanged(AdjustmentEvent e) {
	            Adjustable adjustable = e.getAdjustable();
	            adjustable.setValue(adjustable.getMaximum());
	            verticalBar.removeAdjustmentListener(this);
	        }
	    };
	    verticalBar.addAdjustmentListener(downScroller);
	}

	private void scrollToP(JScrollPane scrollPane) {
		scrollPane.scrollRectToVisible(new Rectangle(0, 0,1,1));
		
	    final JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
	    AdjustmentListener downScroller = new AdjustmentListener() {
	        @Override
	        public void adjustmentValueChanged(AdjustmentEvent e) {
	            Adjustable adjustable = e.getAdjustable();
	            adjustable.setValue(0);
	            verticalBar.removeAdjustmentListener(this);
	        }
	    };
	    verticalBar.addAdjustmentListener(downScroller);
	    
	}

	public void actionSave() {
		commitEdits();

		if( file == null ) {
			actionSaveAs();
		} else {
			try {
				String txt = library.toString();
				write(LineEndings.apply(txt, windowsLineEndings), file.getOutputStream());
				original = txt;
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,e.getMessage(),"",JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/** Writes and closes. What is buffered is only written by the close, so its errors count too. */
	static void write(String text, OutputStream stream) throws IOException {
		try (OutputStream out = new BufferedOutputStream(stream)) {
			out.write(text.getBytes());
		}
	}

	public FileSource getFile(){
		return file;
	}
	
	protected void actionSaveAs() {
		FileSource selected = FileDialogs.save(this, file, null);
		if( selected != null ) {
			String name = null;
			if( file != null ) {
				name = file.getName();
			}

			file = selected;
			actionSave();
			if( !file.getName().equals(name)) {
				firePropertyChange(PROPERTY_NAME_CHANGED, name, file.getName());
			}
		}
	}

	public void revert() throws IOException {
		
		if( file != null ) {
			setFile(file);
		}
		
	}

}
