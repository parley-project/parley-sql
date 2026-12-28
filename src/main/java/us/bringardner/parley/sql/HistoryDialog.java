package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.Box;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class HistoryDialog extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	protected boolean cancel;
	private JComboBox<String> comboBox;
	private JTextArea textArea;
	private JSpinner spinner;
	private int maxHistory;
	private History history;
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			HistoryDialog dialog = new HistoryDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public HistoryDialog() {
		setModalityType(ModalityType.APPLICATION_MODAL);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setUndecorated(true);
		setBounds(100, 100, 450, 300);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.CENTER);
			{
				textArea = new JTextArea();
				scrollPane.setViewportView(textArea);
			}
		}
		{
			JPanel panel = new JPanel();
			contentPanel.add(panel, BorderLayout.NORTH);
			panel.setLayout(new BorderLayout(0, 0));
			{
				JPanel panel_1 = new JPanel();
				FlowLayout flowLayout = (FlowLayout) panel_1.getLayout();
				flowLayout.setAlignment(FlowLayout.RIGHT);
				panel.add(panel_1, BorderLayout.WEST);
				{
					JLabel lblMaxHistory = new JLabel("Max History");
					panel_1.add(lblMaxHistory);
				}
				{
					spinner = new JSpinner();
					spinner.addChangeListener(new ChangeListener() {						
						public void stateChanged(ChangeEvent e) {
							maxHistory = (int) spinner.getValue();
						}
					});
					spinner.setPreferredSize(new Dimension(50, 20));
					spinner.setModel(new SpinnerNumberModel(0, null, null, 1));
					panel_1.add(spinner);
				}
			}
			{
				comboBox = new JComboBox<String>();
				comboBox.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {	
						String tmp = comboBox.getSelectedItem().toString();
						if( !tmp.equals("<History>")) {
							textArea.setText(tmp);
						}
					}
				});
				panel.add(comboBox, BorderLayout.CENTER);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						cancel = false;
						dispose();
					}
				});
				{
					JButton btnClearHistory = new JButton("Clear History");
					btnClearHistory.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							if(JOptionPane.showConfirmDialog(HistoryDialog.this, "Are you sure you want to clear your history?") == JOptionPane.OK_OPTION) {
								history.clearAll();
								history.save();
								ArrayList<String> tmp = new ArrayList<String>();
								
								tmp.add("<History>");
								
								comboBox.setModel(new DefaultComboBoxModel<String>(tmp.toArray(new String[tmp.size()])));
							}
						}
					});
					buttonPane.add(btnClearHistory);
				}
				{
					Component horizontalStrut = Box.createHorizontalStrut(60);
					buttonPane.add(horizontalStrut);
				}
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


	public String showDialog(History history) {
		String ret = null;
		this.history = history;
		
		maxHistory=history.getMaxHistory();
		
		spinner.setModel(new SpinnerNumberModel(maxHistory, 1, 500, 1));

		ArrayList<String> tmp = new ArrayList<String>();
		tmp.add("<History>");
		tmp.addAll(history.getHistory());
		comboBox.setModel(new DefaultComboBoxModel<String>(tmp.toArray(new String[tmp.size()])));
		
		setVisible(true);

		if( !cancel ) {
			history.setMaxHistory(maxHistory);
			ret = textArea.getText().trim();
			if( ret.isEmpty()) {
				ret = null;
			}
		}

		return ret;
	}
}
