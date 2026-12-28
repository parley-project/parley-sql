package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

public class PageGoToDialog extends JDialog {

	private static final System.Logger LOG = System.getLogger(PageGoToDialog.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	protected boolean cancel;
	private JSpinner spinner;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			PageGoToDialog dialog = new PageGoToDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public PageGoToDialog() {
		setModalityType(ModalityType.APPLICATION_MODAL);
		setModal(true);
		setUndecorated(true);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 134, 77);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setLayout(new FlowLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		{
			spinner = new JSpinner();
			((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().addActionListener(new ActionListener() {
				
				@Override
				public void actionPerformed(ActionEvent e) {
					LOG.log(System.Logger.Level.DEBUG, "action e="+e);
					dispose();
				}
			});
			((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().addKeyListener(new KeyAdapter() {
				@Override
				public void keyTyped(KeyEvent e) {
					LOG.log(System.Logger.Level.DEBUG, "e="+e);
					switch (e.getKeyChar()) {
					case KeyEvent.VK_ENTER: dispose();		
						break;
					case KeyEvent.VK_ESCAPE: cancel = true;dispose();		
					break;

					default:
						break;
					}
				}
			});
			
			spinner.setPreferredSize(new Dimension(100, 25));
			spinner.setModel(new SpinnerNumberModel(0, 0, 23000, 1));
			contentPanel.add(spinner);
			
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("Go");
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

	public int show(int cur,int max) {
		cancel = false;
		int ret = -1;
		spinner.setModel(new SpinnerNumberModel(cur+1, 1, max, 1));
		setVisible(true);
		if( !cancel ) {
			ret = ((int) spinner.getValue())-1;
		}
		return ret;
	}
	
}
