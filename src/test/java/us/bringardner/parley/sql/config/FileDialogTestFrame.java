package us.bringardner.parley.sql.config;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class FileDialogTestFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField fileTextField;
	private JCheckBox awtCheckBox;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					FileDialogTestFrame frame = new FileDialogTestFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public FileDialogTestFrame() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1027, 652);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		JScrollPane scrollPane = new JScrollPane();
		contentPane.add(scrollPane, BorderLayout.CENTER);

		JPanel panel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) panel.getLayout();
		flowLayout.setAlignment(FlowLayout.LEFT);
		contentPane.add(panel, BorderLayout.NORTH);

		JLabel lblNewLabel = new JLabel("File:  ");
		panel.add(lblNewLabel);

		fileTextField = new JTextField();
		panel.add(fileTextField);
		fileTextField.setColumns(30);

		JButton browesButton = new JButton("Browse");
		browesButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionBrowse();
			}
		});
		panel.add(browesButton);

		awtCheckBox = new JCheckBox("AWT");
		awtCheckBox.setSelected(true);
		panel.add(awtCheckBox);
	}

	File file;
	protected void actionBrowse() {
		try {
			if( awtCheckBox.isSelected()) {
				FileDialog d = new FileDialog(this);
				if( file != null ) {
					d.setFile(file.getCanonicalPath());
				}
				d.setVisible(true);
				String tmp = d.getFile();
				if( tmp != null ) {
					file = new File(tmp);
					fileTextField.setText(tmp);
				}

			}
		} catch(IOException e) {
			e.printStackTrace();
		}

	}

}
