package us.bringardner.parley.sql.config;

import javax.swing.JOptionPane;
import us.bringardner.parley.sql.FileDialogs;
import us.bringardner.parley.files.FileSource;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import java.awt.Component;

import javax.swing.Box;

import us.bringardner.parley.sql.ParleySqlClassLoader;

public class JarFileDialog extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JTextField nameTextField;
	private JTextField pathTextField;
	protected boolean cancel;

	private DefaultListModel<String> model = new DefaultListModel<String>();
	private DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<String>();
	private String lastJar;
	private FileSource dir;
	private JList<String> list;
	private JComboBox<String> driverComboBox;


	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			JarFileDialog dialog = new JarFileDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.showDialog();
			if( !dialog.isCancel()) {
				JarFile jar = dialog.getJarFile();
				dialog.showDialog(jar);
				if( !dialog.isCancel()) {

				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public JarFileDialog() {
		setLocationRelativeTo(null);
		setBounds(100, 100, 698, 415);
		setModal(true);
		// the window's close button is a cancel, not an OK
		addWindowListener(new java.awt.event.WindowAdapter() {
			@Override
			public void windowClosing(java.awt.event.WindowEvent e) {
				cancel = true;
			}
		});
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));

		JPanel panel = new JPanel();
		contentPanel.add(panel, BorderLayout.NORTH);
		panel.setLayout(new GridLayout(4, 0, 0, 0));
		{
			JPanel panel_1 = new JPanel();
			panel.add(panel_1);
			panel_1.setLayout(new BorderLayout(0, 0));
			{
				JLabel lblName = new JLabel("  Name:  ");
				panel_1.add(lblName, BorderLayout.WEST);
			}
			{
				nameTextField = new JTextField();
				panel_1.add(nameTextField, BorderLayout.CENTER);
				nameTextField.setColumns(10);
			}
			{
				Component horizontalStrut = Box.createHorizontalStrut(65);
				panel_1.add(horizontalStrut, BorderLayout.EAST);
			}
		}
		{
			JPanel panel_1 = new JPanel();
			panel.add(panel_1);
			panel_1.setLayout(new BorderLayout(0, 0));
			{
				JLabel lblPath = new JLabel("    Path:  ");
				panel_1.add(lblPath, BorderLayout.WEST);
			}
			{
				JButton btnBrowse = new JButton("Browse");
				btnBrowse.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						actionBrowse();
					}
				});
				panel_1.add(btnBrowse, BorderLayout.EAST);
			}
			{
				pathTextField = new JTextField();
				pathTextField.addFocusListener(new FocusAdapter() {
					@Override
					public void focusLost(FocusEvent e) {
						setDrivers();
					}
				});
				pathTextField.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						setDrivers();
					}
				});
				panel_1.add(pathTextField, BorderLayout.CENTER);
				pathTextField.setColumns(10);
			}
		}
		{
			JPanel panel_1 = new JPanel();
			panel.add(panel_1);
			panel_1.setLayout(new BorderLayout(0, 0));
			{
				JLabel lblDriver = new JLabel("  Driver:  ");
				panel_1.add(lblDriver, BorderLayout.WEST);
			}
			{
				driverComboBox = new JComboBox<>(comboModel);
				panel_1.add(driverComboBox, BorderLayout.CENTER);
			}
		}
		{
			JPanel panel_1 = new JPanel();
			panel.add(panel_1);
			{
				JButton btnAddResource = new JButton("Add Resource");
				btnAddResource.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						actionAddResources();
					}
				});
				panel_1.add(btnAddResource);
			}
		}


		JScrollPane scrollPane = new JScrollPane();
		contentPanel.add(scrollPane, BorderLayout.CENTER);
		{
			list = new JList<>(model);
			scrollPane.setViewportView(list);
			final JPopupMenu pu = new JPopupMenu("Actions");
			JMenuItem i2 = new JMenuItem("Delete");
			i2.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					actionDelete();
				}
			});

			pu.add(i2);
			list.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					if( e.getButton() == MouseEvent.BUTTON3) {
						MouseEvent evt = SwingUtilities.convertMouseEvent(e.getComponent(), e, JarFileDialog.this);
						pu.show(JarFileDialog.this, evt.getX(),evt.getY());
					}
				}
			});
		}

		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				JButton cancelButton = new JButton("Cancel");
				cancelButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						cancel = true;
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
	}

	protected void actionDelete() {
		int idx = list.getSelectedIndex();
		model.remove(idx);
	}



	public boolean isCancel() {
		return cancel;
	}

	protected void actionBrowse() {
		FileSource current = null;
		String path = pathTextField.getText();
		if( path != null && !path.isEmpty()) {
			try {
				current = FileSource.of(path);
			} catch (IOException e) {
				// start in the last folder
			}
		}
		FileSource file = chooseJar(current);
		if( file != null ) {
			pathTextField.setText(file.getAbsolutePath());
			lastJar = null;
			setDrivers();
		}
	}

	/** A file on this computer, or null: Java can only load a driver from a local file. */
	private FileSource chooseJar(FileSource current) {
		FileSource file = FileDialogs.openWithHidden(this, current, dir);
		if( file == null ) {
			return null;
		}
		try {
			file.toFile();
			dir = file.getParentFile();
		} catch (IOException | UnsupportedOperationException e) {
			JOptionPane.showMessageDialog(this, "A driver jar has to be a file on this computer.", "", JOptionPane.ERROR_MESSAGE);
			return null;
		}
		return file;
	}

	protected void actionAddResources() {
		FileSource file = chooseJar(null);
		if( file != null ) {
			model.addElement(file.getAbsolutePath());
		}
	}



	public JarFile getJarFile() {
		JarFile ret = new JarFile();
		ret.setName(nameTextField.getText().trim());
		ret.setPath(pathTextField.getText());
		Object obj = driverComboBox.getSelectedItem();
		if( obj != null ) {
			ret.setDriver(obj.toString());
		}
		List<String> resources = new ArrayList<>();
		for(int idx=0,sz=model.getSize(); idx < sz; idx++ ) {
			resources.add(model.getElementAt(idx));
		}

		ret.setResources(resources);

		return ret;
	}

	public void showDialog() {
		setLocationRelativeTo(null);
		cancel = false;
		setVisible(true);
	}

	public void showDialog(JarFile file) {
		setLocationRelativeTo(null);
		nameTextField.setText(file.getName());
		pathTextField.setText(file.getPath());
		model.removeAllElements();

		// a downloaded driver has no resources
		if( file.getResources() != null ) {
			for(String s : file.getResources()) {
				model.addElement(s);
			}
		}
		setDrivers();
		selectDriver(file.getDriver());
		showDialog();
	}

	/** Choose this driver class, adding it to the choices if the jar didn't name it. */
	private void selectDriver(String driver) {
		if( driver != null && !driver.trim().isEmpty()) {
			if( comboModel.getIndexOf(driver) < 0 ) {
				comboModel.addElement(driver);
			}
			comboModel.setSelectedItem(driver);
		}
	}

	private void setDrivers() {
		String path = pathTextField.getText();
		if( !path.equals(lastJar)) {
			String org = null;
			if( comboModel.getSize() > 0 ) {
				Object obj = comboModel.getSelectedItem();
				if( obj != null) {
					org = obj.toString().trim();
					if( org.isEmpty()) {
						org = null;
					}
				}
			}

			comboModel.removeAllElements();
			FileSource file = null;
			try {
				if( !path.isEmpty()) {
					file = FileSource.of(path);
					if( !file.exists()) {
						file = null;
					}
				}
			} catch (IOException e) {
				file = null;
			}
			if( file != null ) {
				ParleySqlClassLoader cl = new ParleySqlClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());
				try {
					cl.addUrl(file.toFile().toURI().toURL());
					List<String> lst = cl.findDrivers();
					for (String s : lst) {
						comboModel.addElement(s);
					}
					selectDriver(org != null && lst.contains(org) ? org : null);
				} catch (MalformedURLException e) {
				} finally {
					try {
						cl.close();
					} catch (IOException e) {
					}
				}
			}
		}
		lastJar = path;

	}



}
