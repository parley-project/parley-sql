package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

public class ExpandedSqlFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private RSyntaxTextArea sqlEditorPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ExpandedSqlFrame frame = new ExpandedSqlFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ExpandedSqlFrame(String sql) {
			this();
			// strip lines that start with a comment
			StringBuilder tmp = new StringBuilder();
			for(String line : sql.split("[\n]")) {
				if( !line.startsWith("--")) {
					tmp.append(line);
					tmp.append('\n');
				}
			}
			sqlEditorPane.setText(tmp.toString());
	}
	
	
	/**
	 * Create the frame.
	 */
	public ExpandedSqlFrame() {
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 940, 710);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);
		
		JScrollPane scrollPane = new JScrollPane();
		contentPane.add(scrollPane, BorderLayout.CENTER);
		
		sqlEditorPane = new RSyntaxTextArea();


		sqlEditorPane.setSyntaxEditingStyle(RSyntaxTextArea.SYNTAX_STYLE_SQL);
		sqlEditorPane.setCodeFoldingEnabled(true);

		
		scrollPane.setViewportView(sqlEditorPane);
	}

}
