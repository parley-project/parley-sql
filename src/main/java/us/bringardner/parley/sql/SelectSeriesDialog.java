package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import us.bringardner.parley.simplechart.ISeries;
import java.awt.GridLayout;

public class SelectSeriesDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();	
	private JPanel seriesPanel;
	protected boolean cancel=false;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			SelectSeriesDialog dialog = new SelectSeriesDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public SelectSeriesDialog() {
		setModal(true);
		setBounds(100, 100, 534, 136);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.CENTER);

			seriesPanel = new JPanel();
			scrollPane.setViewportView(seriesPanel);
			seriesPanel.setLayout(new GridLayout(0, 1, 0, 0));

		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.CENTER));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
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
				buttonPane.add(cancelButton);
			}
		}
	}

	public boolean showDialog(List<ISeries> list) {
		setModal(true);
		for(ISeries s : list) {
			seriesPanel.add(new SeriesEditPanel(s));
		 }
		setVisible(true);
		return !cancel;
	}
}
