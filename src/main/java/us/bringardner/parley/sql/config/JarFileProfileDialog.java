package us.bringardner.parley.sql.config;

import us.bringardner.parley.sql.Background;

import us.bringardner.parley.files.FileSource;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.JEditorPane;
import javax.swing.JSpinner;

public class JarFileProfileDialog extends JDialog {

	private static final System.Logger LOG = System.getLogger(JarFileProfileDialog.class.getName());

	/**
	 * 
	 */
	public static final long serialVersionUID = 1L;
	


	private DefaultComboBoxModel<String> driverComboModel = new DefaultComboBoxModel<String>();
	private DefaultComboBoxModel<String> profileComboModel = new DefaultComboBoxModel<String>(new String[0] );
	private final JPanel contentPanel = new JPanel();
	private JTextField urlFld;
	private JTextField userFld;
	private JPasswordField passwordFld;
	private JarFileProfile profile ;
	protected boolean cancel;
	private JComboBox<String> nameCombo;
	private JCheckBox chckbxSavePassword;
	private JCheckBox chckbxAutoConnect;
	private JTextField commentField;
	private JSpinner keepAliveFreqSpinner;
	private JEditorPane keepAliveEditorPane;
	private JButton btnGetDriver;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			JarFileProfileDialog dialog = new JarFileProfileDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.showDialog();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static JarFileProfile getAutoStart() throws IOException {
		Configuration conf = Configuration.getInstance();
		String nm = conf.getAutoStartProfile();
		if( nm != null ) {
			for(JarFileProfile p : Configuration.getInstance().getProfiles()) {
				if( nm.equals(p.getName())) {
					return p;
				}
			}
		}

		return null;
	}

	public static JarFile getJarFileByDriverName(String className) throws IOException {
		List<JarFile> jars = Configuration.getInstance().getExternalJars();
		for (JarFile ej : jars) {
			if( className.equals(ej.getDriver()) ) {
				return ej;
			}

		}
		return null;
	}

	public static JarFile getExternalJarByName(String name) throws IOException {
		List<JarFile> jars = Configuration.getInstance().getExternalJars();
		for (JarFile ej : jars) {
			if( name.equals(ej.getName()) ) {
				return ej;
			}
		}

		return null;
	}

	public JarFileProfile showDialog(JarFileProfile config) throws IOException {
		initJdbcConfigFromPrefs();
		this.profile = new JarFileProfile(config);
		cancel = false;
		String nm = config.getName();
		if( nm != null ) {
			if( profileComboModel.getIndexOf(nm) < 0 ) {
				profileComboModel.insertElementAt(nm, 0);
			}
		}
		nameCombo.setSelectedItem(nm == null ? "":nm);
		String tmp = config.getPassword();
		passwordFld.setText(tmp == null ?"":tmp);
		tmp = config.getUrl();
		urlFld.setText(tmp == null ?"":tmp);
		tmp = config.getUser();
		userFld.setText(tmp == null ?"":tmp);
		tmp = config.getComment();
		commentField.setText(tmp == null ?"":tmp);
		chckbxSavePassword.setSelected(config.isSavePassword());

		tmp = config.getKeepAliveSQL();
		keepAliveEditorPane.setText(tmp == null ?"":tmp);

		int seconds = config.getKeepAliveTimeInSeconds();
		keepAliveFreqSpinner.setValue(seconds/60);
		
		setVisible(true);
		if(!cancel) {
			updateConfig();
			config = this.profile;
			Configuration.getInstance().addOrUpdate(profile,chckbxAutoConnect.isSelected());
			saveJdbcConfigPrefs();
		}

		return config;
	}


	private void configExternalJars() throws IOException {
		//  set the driver combo based on external jars
		driverComboModel.removeAllElements();
		for(JarFile cnf : Configuration.getInstance().getExternalJars()) {
			driverComboModel.addElement(cnf.getName());	
		}
		if( profile != null ) {
			driverComboModel.setSelectedItem(profile.getName());
		}

	}

	private void initJdbcConfigFromPrefs() throws IOException {
		List<JarFileProfile> profile = Configuration.getInstance().getProfiles();
		for (JarFileProfile pp : profile) {
			String n = pp.getName();
			if( profileComboModel.getIndexOf(n) < 0 ) {
				profileComboModel.insertElementAt(n, 0);
			}
		}
	}

	private void saveJdbcConfigPrefs() {

		Background.run(new Runnable() {
			
			@Override
			public void run() {
				try {
					Configuration.getInstance().save();
				} catch (IOException e) {
					LOG.log(System.Logger.Level.WARNING, e.toString(), e);
					JOptionPane.showMessageDialog(null,e.getMessage(), "Could not save configuration", JOptionPane.ERROR_MESSAGE);
				}
			}
		});

	}

	public JarFileProfile showDialog() throws IOException {
		JarFileProfile ret = showDialog(new JarFileProfile());
		if( cancel ) {
			ret = null;
		}

		return ret;
	}


	/**
	 * Create the dialog.
	 * @throws IOException 
	 */
	public JarFileProfileDialog() {
		setModal(true);
		//setAlwaysOnTop(true);
		// the window's close button is a cancel, not an OK
		addWindowListener(new java.awt.event.WindowAdapter() {
			@Override
			public void windowClosing(java.awt.event.WindowEvent e) {
				cancel = true;
			}
		});
		setModalityType(ModalityType.DOCUMENT_MODAL);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 877, 711);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);

		JLabel lblName = new JLabel("Name:");
		lblName.setBounds(24, 45, 73, 14);
		contentPanel.add(lblName);

		JLabel lblUrl = new JLabel("URL:");
		lblUrl.setBounds(24, 203, 46, 14);
		contentPanel.add(lblUrl);

		urlFld = new JTextField();
		urlFld.setBounds(159, 196, 376, 28);
		contentPanel.add(urlFld);
		urlFld.setColumns(10);

		JLabel lblUser = new JLabel("User:");
		lblUser.setBounds(24, 97, 46, 14);
		contentPanel.add(lblUser);

		userFld = new JTextField();
		userFld.setBounds(159, 90, 291, 28);
		contentPanel.add(userFld);
		userFld.setColumns(10);
		passwordFld = new JPasswordField();
		passwordFld.setBounds(159, 143, 291, 33);
		// typing replaces what's there, which may stand for a password not yet read from the keystore
		passwordFld.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				passwordFld.selectAll();
			}
		});
		contentPanel.add(passwordFld);

		JLabel lblPassword = new JLabel("Password");
		lblPassword.setBounds(24, 152, 82, 14);
		contentPanel.add(lblPassword);

		JComboBox<String>comboBox = new JComboBox<>();
		comboBox.setEditable(true);
		comboBox.setModel(driverComboModel);
		comboBox.setBounds(159, 248, 260, 28);
		contentPanel.add(comboBox);

		JLabel lblDriver = new JLabel("<html>Driver<br>Config:</html>");
		lblDriver.setBounds(24, 248, 123, 28);
		contentPanel.add(lblDriver);

		nameCombo = new JComboBox<>(profileComboModel);
		nameCombo.addItemListener(new ItemListener() {

			@Override
			public void itemStateChanged(ItemEvent e) {
				setFromPrefs();
				profile = new JarFileProfile();
				updateConfig();
			}
		});

		nameCombo.setEditable(true);
		nameCombo.setBounds(159, 38, 291, 28);
		contentPanel.add(nameCombo);

		chckbxSavePassword = new JCheckBox("Save Password");
		chckbxSavePassword.setBounds(472, 142, 197, 34);
		contentPanel.add(chckbxSavePassword);

		chckbxAutoConnect = new JCheckBox("Auto Connect");
		chckbxAutoConnect.setBounds(472, 38, 209, 29);
		contentPanel.add(chckbxAutoConnect);

		JButton btnManageJars = new JButton("Manage Jars");
		btnManageJars.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionManageJars();
			}
		});
		btnManageJars.setBounds(472, 248, 116, 29);
		contentPanel.add(btnManageJars);

		btnGetDriver = new JButton("Get Driver...");
		btnGetDriver.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionGetDriver();
			}
		});
		btnGetDriver.setBounds(600, 248, 150, 29);
		contentPanel.add(btnGetDriver);

		JLabel lblComment = new JLabel("Comment:");
		lblComment.setBounds(24, 310, 116, 14);
		contentPanel.add(lblComment);

		commentField = new JTextField();
		commentField.setBounds(159, 303, 429, 28);
		contentPanel.add(commentField);
		commentField.setColumns(10);
		
		JLabel lblNewLabel = new JLabel("Keep alive :");
		lblNewLabel.setBounds(25, 361, 123, 16);
		contentPanel.add(lblNewLabel);
		
		keepAliveEditorPane = new JEditorPane();
		keepAliveEditorPane.setBounds(159, 361, 411, 101);
		contentPanel.add(keepAliveEditorPane);
		
		JLabel lblNewLabel_1 = new JLabel("Keep alive frequency (In minutes): ");
		lblNewLabel_1.setBounds(24, 489, 244, 44);
		contentPanel.add(lblNewLabel_1);
		
		keepAliveFreqSpinner = new JSpinner();
		keepAliveFreqSpinner.setBounds(261, 495, 54, 33);
		keepAliveFreqSpinner.setModel(new SpinnerNumberModel(5, 0, 100, 1));
		contentPanel.add(keepAliveFreqSpinner);
		
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);

			JButton btnTest = new JButton("Test Connection");
			btnTest.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					testConnection();
				}
			});

			JButton btnRemove = new JButton("Remove");
			btnRemove.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					actionRemove();
				}
			});
			buttonPane.add(btnRemove);
			buttonPane.add(btnTest);

			JPanel panel = new JPanel();
			panel.setPreferredSize(new Dimension(150, 10));
			buttonPane.add(panel);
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
		try {
			configExternalJars();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error loading configuration", JOptionPane.ERROR_MESSAGE);
		}
	}

	protected void actionRemove() {
		if(profile != null ) {
			String nm = profile.getName();
			profile = null;
			if( nm != null ) {
				if( !(nm=nm.trim()).isEmpty()) {
					profileComboModel.removeElement(nm);
					Configuration cnf = Configuration.getInstance();
					cnf.removeProfile(nm);
					saveJdbcConfigPrefs();
					clear();
				}
			} 
		}
	}

	protected  void actionManageJars() {
		try {
			Configuration conf = Configuration.getInstance();

			List<JarFile> jars = conf.getExternalJars();
			JarFileListDialog dialog = new JarFileListDialog();
			dialog.setJars(jars);

			dialog.setVisible(true);
			if( !dialog.isCancel()) {
				conf.setExternalJars(dialog.getJars());
				saveJdbcConfigPrefs();
				configExternalJars();
			}
		} catch(IOException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error manageing configuration", JOptionPane.ERROR_MESSAGE);
		}
	}

	protected void actionGetDriver() {
		final DriverCatalog choice = (DriverCatalog) JOptionPane.showInputDialog(this,
				"Which database?\nIts driver is downloaded from Maven Central the first time.", "Get Driver",
				JOptionPane.QUESTION_MESSAGE, null, DriverCatalog.values(), DriverCatalog.MYSQL);
		if (choice == null) {
			return;
		}
		final String label = btnGetDriver.getText();
		btnGetDriver.setEnabled(false);
		btnGetDriver.setText("Downloading...");

		new SwingWorker<FileSource, Void>() {
			@Override
			protected FileSource doInBackground() throws Exception {
				return DriverInstaller.download(choice.getDownloadUri(), choice.getFileName(), choice.getSha256(),
						DriverInstaller.getDriverDirectory(), DriverInstaller::openUrl);
			}

			@Override
			protected void done() {
				btnGetDriver.setText(label);
				btnGetDriver.setEnabled(true);
				try {
					useDriver(choice, get());
				} catch (Exception e) {
					Throwable cause = e instanceof ExecutionException ? e.getCause() : e;
					LOG.log(System.Logger.Level.WARNING, cause.toString(), cause);
					JOptionPane.showMessageDialog(JarFileProfileDialog.this,
							"Could not get the " + choice + " driver.\n" + cause,
							"Get Driver", JOptionPane.ERROR_MESSAGE);
				}
			}
		}.execute();
	}

	/** Save a driver entry for the downloaded jar and select it. */
	private void useDriver(DriverCatalog choice, FileSource jar) throws IOException {
		JarFile entry = DriverInstaller.register(Configuration.getInstance().getExternalJars(), choice, jar);
		saveJdbcConfigPrefs();
		configExternalJars();
		driverComboModel.setSelectedItem(entry.getName());
		if (DriverCatalog.isUntouchedUrl(urlFld.getText())) {
			urlFld.setText(choice.getSampleUrl());
		}
	}

	protected void setFromPrefs() {
		if( isVisible()) {
			String nm = (String) nameCombo.getSelectedItem();
			if( nm == null ) {
				clear();
				return;
			}
			Configuration cnf = Configuration.getInstance();
			
			nm = nm.trim();
			JarFileProfile prof = null;
			try {
				prof = getProfileByName(nm);
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this, e.getMessage(), "Error manageing configuration", JOptionPane.ERROR_MESSAGE);
			}

			if( prof == null ) {
				// new profile
				prof = new JarFileProfile();
				prof.setName(nm);
			}

			if(nm.equals(cnf.getAutoStartProfile())) {
				chckbxAutoConnect.setSelected(true);
			} else {
				chckbxAutoConnect.setSelected(false);
			}
			JarFile jar = cnf.findJarByName(prof.getJarFilePath());

			driverComboModel.setSelectedItem(jar == null ? "":jar.getName());
			urlFld.setText(prof.getUrl());
			chckbxSavePassword.setSelected(prof.isSavePassword());
			passwordFld.setText(prof.getPassword());
			userFld.setText(prof.getUser());
			commentField.setText(prof.getComment());
			keepAliveEditorPane.setText(prof.getKeepAliveSQL());
			int seconds = prof.getKeepAliveTimeInSeconds();
			keepAliveFreqSpinner.setValue(seconds/60);
		}
	}

	private JarFileProfile getProfileByName(String nm) throws IOException {
		for (JarFileProfile p : Configuration.getInstance().getProfiles()) {
			if( nm.equals(p.getName())) {
				return p;
			}
		}

		return null;
	}

	protected void testConnection() {
		try {
			updateConfig();
			profile.connect();
			//  don't want to leak connections.
			profile.close();
			JOptionPane.showMessageDialog(this, "Connection established","Test Connection",JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(),"Test Connection",JOptionPane.ERROR_MESSAGE);
		}

	}

	private void clear() {
		driverComboModel.setSelectedItem("");
		nameCombo.setSelectedItem("");
		passwordFld.setText("");
		urlFld.setText("");
		userFld.setText("");
		commentField.setText("");
		chckbxAutoConnect.setSelected(false);
		chckbxSavePassword.setSelected(false);
		keepAliveEditorPane.setText("");
		keepAliveFreqSpinner.setValue(0);
	}

	private void updateConfig() {
		if( profile == null ) {
			profile = new JarFileProfile();
		}

		Object o = driverComboModel.getSelectedItem();
		if( o != null ) {
			String jarx = driverComboModel.getSelectedItem().toString();

			JarFile ext = null;
			try {
				ext = getExternalJarByName(jarx);
			} catch (IOException e) {
				JOptionPane.showMessageDialog(this, e.getMessage(), "Error manageing configuration", JOptionPane.ERROR_MESSAGE);
			}
			if( ext != null ) {
				profile.setJarFilePath(ext.getName());
			}
		}
		profile.setName(nameCombo.getSelectedItem().toString());
		profile.setPassword( new String(passwordFld.getPassword()));
		profile.setUrl(urlFld.getText());
		profile.setUser(userFld.getText());
		profile.setComment(commentField.getText());
		profile.setSavePassword(chckbxSavePassword.isSelected());
		profile.setKeepAliveSQL(keepAliveEditorPane.getText());
		int minutes = (int) keepAliveFreqSpinner.getValue();
		profile.setKeepAliveTimeInSeconds(minutes*60);
	}
}
