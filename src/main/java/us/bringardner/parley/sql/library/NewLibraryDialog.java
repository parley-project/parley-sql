package us.bringardner.parley.sql.library;

import us.bringardner.parley.sql.FileDialogs;
import java.io.IOException;
import us.bringardner.parley.files.FileSource;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class NewLibraryDialog extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JTextField nameTextField;
	private JTextField locationTextField;
	private boolean canceled;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			NewLibraryDialog dialog = new NewLibraryDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public NewLibraryDialog() {
		setBounds(100, 100, 603, 220);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);
		
		JLabel lblName = new JLabel("Name:  ");
		lblName.setBounds(35, 43, 46, 14);
		contentPanel.add(lblName);
		
		nameTextField = new JTextField();
		nameTextField.setBounds(85, 40, 333, 20);
		contentPanel.add(nameTextField);
		nameTextField.setColumns(40);
		
		JLabel lblLocation = new JLabel("Location:  ");
		lblLocation.setBounds(35, 90, 58, 14);
		contentPanel.add(lblLocation);
		
		locationTextField = new JTextField();
		locationTextField.setBounds(85, 87, 333, 20);
		contentPanel.add(locationTextField);
		locationTextField.setColumns(10);
		
		JButton btnBrowse = new JButton("Browse");
		btnBrowse.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionBrowse();
			}
		});
		btnBrowse.setBounds(445, 86, 89, 23);
		contentPanel.add(btnBrowse);
		
		JCheckBox chckbxGlobal = new JCheckBox("Global");
		chckbxGlobal.setBounds(445, 39, 97, 23);
		contentPanel.add(chckbxGlobal);
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.CENTER));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						actionOk();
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
						actionCancel();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
	}

	protected void actionCancel() {
		this.canceled = true;
		dispose();
	}

	protected void actionOk() {
		dispose();
	}

	protected void actionBrowse() {
		FileSource start = null;
		try {
			if( !locationTextField.getText().isEmpty()) {
				start = FileSource.of(locationTextField.getText());
			}
		} catch (IOException e) {
			// start in the home folder
		}
		FileSource dir = FileDialogs.folder(this, start);
		if( dir != null ) {
			locationTextField.setText(dir.getAbsolutePath());
		}
	}
	
	public Library showDialog() {
		setLocationRelativeTo(null);
		setModal(true);
		setAlwaysOnTop(true);
		setVisible(true);
		if( canceled ) {
			return null;
		}
		
		Library ret = new Library();
		ret.setName(nameTextField.getText());
		//ret.setLocation(new File(locationTextField.getText()));
		
		return ret;
	}
}
