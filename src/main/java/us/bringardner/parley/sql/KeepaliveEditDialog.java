package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.JEditorPane;
import javax.swing.border.TitledBorder;

import us.bringardner.parley.sql.config.Configuration;
import us.bringardner.parley.sql.config.JarFileProfile;

import java.awt.event.ActionListener;
import java.io.IOException;
import java.awt.event.ActionEvent;
import us.bringardner.parley.core.NamedThreadFactory;

public class KeepaliveEditDialog extends JDialog {

	private static final System.Logger LOG = System.getLogger(KeepaliveEditDialog.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JSpinner spinner;
	private JEditorPane dtrpnSelect;
	private boolean cancel;
	private boolean save;   

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			KeepaliveEditDialog dialog = new KeepaliveEditDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public KeepaliveEditDialog() {
		// the window's close button is a cancel, not an OK
		addWindowListener(new java.awt.event.WindowAdapter() {
			@Override
			public void windowClosing(java.awt.event.WindowEvent e) {
				cancel = true;
			}
		});
		setBounds(100, 100, 646, 372);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JPanel panel = new JPanel();
			FlowLayout flowLayout = (FlowLayout) panel.getLayout();
			flowLayout.setAlignment(FlowLayout.LEFT);
			contentPanel.add(panel, BorderLayout.NORTH);
			{
				JLabel lblNewLabel_1 = new JLabel("Keepalive frequency (in minutes)");
				panel.add(lblNewLabel_1);
			}
			{
				spinner = new JSpinner(new SpinnerNumberModel(5, 0, 60, 1));
				panel.add(spinner);
			}
		}
		{
			dtrpnSelect = new JEditorPane();
			dtrpnSelect.setText("select 1");
			dtrpnSelect.setBorder(new TitledBorder(null, "Keep Alive SQL", TitledBorder.LEADING, TitledBorder.TOP, null, null));
			contentPanel.add(dtrpnSelect, BorderLayout.CENTER);
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.CENTER));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("Use this for now");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						actionOk();
					}
				});
				{
					JButton btnSave = new JButton("Save");
					btnSave.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							actionSave();
						}
					});
					buttonPane.add(btnSave);
				}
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
		{
			JLabel lblNewLabel = new JLabel("Connection Name");
			getContentPane().add(lblNewLabel, BorderLayout.NORTH);
			lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		}
	}

	protected void actionOk() {
		dispose();
		
	}

	protected void actionSave() {
		save = true;
		dispose();		
	}

	protected void actionCancel() {
		cancel = true;
		dispose();
		
	}
	
	public void showDialog(JarFileProfile profile) {
		spinner.setValue(profile.getKeepAliveTimeInSeconds()/60);
		dtrpnSelect.setText(profile.getKeepAliveSQL());
		cancel = false;
		save = false;
		setModal(true);
		setVisible(true);
		if( !cancel) {
			int val = (Integer) spinner.getValue();
			profile.setKeepAliveTimeInSeconds(val*60);
			profile.setKeepAliveSQL(dtrpnSelect.getText());
			if( save ) {
				new NamedThreadFactory("parley-sql-save").daemon(false).newThread(new Runnable() {
					
					@Override
					public void run() {
						try {
							Configuration.getInstance().save();
						} catch (IOException e) {
							LOG.log(System.Logger.Level.WARNING, e.toString(), e);
							JOptionPane.showMessageDialog(null,e.getMessage(), "Could not save configuration", JOptionPane.ERROR_MESSAGE);
						}
					}
				}).start();
			}
		}
		
	}

}
