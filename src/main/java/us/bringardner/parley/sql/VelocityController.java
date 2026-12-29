package us.bringardner.parley.sql;

import us.bringardner.parley.files.FileSource;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import us.bringardner.parley.core.NamedThreadFactory;

public class VelocityController extends JPanel {

	private static final System.Logger LOG = System.getLogger(VelocityController.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final String PREF_LAST_VM = "LAST_VM";	
	private FileSource file;
	private String originalText="";
	private FileSource _dir;
	private RSyntaxTextArea editorPane;
	private JLabel lblFileName;
	private Preferences prefs = Preferences.userNodeForPackage(getClass());

	/**
	 * Create the panel.
	 */
	public VelocityController() {
		setLayout(new BorderLayout(0, 0));

		JPanel buttonPanel = new JPanel();
		add(buttonPanel, BorderLayout.NORTH);

		lblFileName = new JLabel("File Name");
		buttonPanel.add(lblFileName);

		JButton btnClear = new JButton("Clear");
		btnClear.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionClear();
			}
		});
		buttonPanel.add(btnClear);

		JButton btnOpen = new JButton("Open");
		btnOpen.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionOpen();
			}
		});
		buttonPanel.add(btnOpen);

		JButton btnSave = new JButton("Save");
		btnSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSave();
			}
		});
		buttonPanel.add(btnSave);

		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);

		editorPane = new RSyntaxTextArea();
		editorPane.setSyntaxEditingStyle(RSyntaxTextArea.SYNTAX_STYLE_SQL);
		editorPane.setCodeFoldingEnabled(true);

		scrollPane.setViewportView(editorPane);
		new NamedThreadFactory("parley-sql-macro-label").newThread(new Runnable() {

			@Override
			public void run() {

				while(true) {
					try {
						Thread.sleep(100);
					} catch (InterruptedException e) {
					}
					String l = file == null ? "":file.getName();
					if( hasChanged()) {
						l = "* "+l;
					}
					if( !lblFileName.getText().equals(l)) {
						final String newLabel = l;
						SwingUtilities.invokeLater(new Runnable() {
							@Override
							public void run() {
								lblFileName.setText(newLabel);
							}
						});
					}
				}
			}
		}).start();

		String lastVm = prefs.get(PREF_LAST_VM, null) ;
		if( lastVm != null ) {
			try {
				FileSource lf = FileSource.of(lastVm);
				if( lf.exists()) {
					load(lf);
				}
			} catch (IOException e) {
				// the last macro file can't be read: start empty
			}
		}


	}

	protected void actionOpen() {
		if( hasChanged()) {
			if( JOptionPane.showConfirmDialog(this," There are unsaved changes.\nDo you want to discard them?") != JOptionPane.OK_OPTION) {
				return;
			}
		}

		FileSource tmp = FileDialogs.open(this, file, _dir);
		if( tmp != null ) {
			load(tmp);
		}


	}

	private void load(FileSource tmp) {
		file = tmp;

		Scanner in = null;
		try {
			StringBuilder data = new StringBuilder();
			in = new Scanner(tmp.getInputStream());
			while( in.hasNextLine()) {
				data.append(in.nextLine()+"\n");
			}
			originalText = data.toString();
			editorPane.setText(originalText);
			lblFileName.setText(tmp.getName());
			setDir();

		} catch (Exception e) {
			LOG.log(System.Logger.Level.WARNING, e.toString(), e);
		} finally {
			if(in != null){
				in .close();
			} 
		}

	}

	private boolean hasChanged() {
		return !editorPane.getText().equals(originalText);
	}

	protected void actionSave() {
		FileSource tmp = FileDialogs.save(this, file, _dir);
		if( tmp != null ) {
			try {
				if( tmp.exists()) {
					if( JOptionPane.showConfirmDialog(this,tmp.getName()+" already exists.  Do you want to over write it?") != JOptionPane.OK_OPTION) {
						return;
					}
				}
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this, "Can't save "+tmp, "", JOptionPane.ERROR_MESSAGE);
				return;
			}
			write(tmp);
		}
	}

	private void write(FileSource tmp) {
		OutputStream out = null;
		try {
			out = tmp.getOutputStream();
			String text = editorPane.getText();
			out.write(text.getBytes());
			// closing can fail too, and the text isn't saved if it does
			out.close();
			originalText = text;
			lblFileName.setText(tmp.getName());
			file = tmp;
			setDir();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Can't save "+tmp, "", JOptionPane.ERROR_MESSAGE);
		} finally {
			try {
				out.close();
			} catch (Exception e2) {}
		}


	}

	private void setDir() {
		if( file != null ) {
			try {
				this._dir = file.getParentFile();
			} catch (IOException e) {
				this._dir = null;
			}
			prefs.put(PREF_LAST_VM, file.getAbsolutePath());
			prefs.write();
		}
	}

	protected void actionClear() {
		file = null;
		originalText = "";
		editorPane.setText(originalText);

	}

	public String getText() {
		return editorPane.getText();
	}


	public static void main(String [] args) {

		VelocityController vc = new VelocityController();
		try {
			vc.load(FileSource.of("C:\\JdbcTool\\MacroExample.vm"));
		} catch (IOException e) {
			e.printStackTrace();
		}
		String tmp = vc.getMacros();
		System.out.println("Macros = "+tmp);

		System.exit(0);
	}

	private String getMacros() {
		StringBuilder ret = new StringBuilder();
		//#macro( cnt_loose_notes $cus_table $table )
		Pattern p = Pattern.compile("#macro(\\s*)[(].*[)]");
		String text = editorPane.getText();
		Matcher m = p.matcher(text);

		while (m.find()) {
			int start = m.start(1);
			int end = m.end();
			if( start >= 0 ) {
				String val = text.substring(start, end).replace('$', ' ').trim();
				int idx1= val.indexOf('(');
				if( idx1 >=0) {
					int idx = val.indexOf(')');
					if( idx > 0 ) {
						val = val.substring(idx1+1, idx).trim();
						ret.append(val+"\n");
					}
				}
			} else {
				//System.out.println("start="+start+" end = "+end+" text = '"+text+"'");
			}
		}

		return ret.toString();
	}
}
