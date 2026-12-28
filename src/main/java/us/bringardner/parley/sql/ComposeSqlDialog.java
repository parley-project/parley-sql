package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.border.EmptyBorder;

import us.bringardner.parley.sql.database.DatabaseMutableTreeNode;

public class ComposeSqlDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private DatabaseMutableTreeNode databaseTreeNode ;
	private JTree databaseTree;
	private JPanel databaseTreePanel;
	private JList<String> columnList;
	private JEditorPane editorPane;

	
		
	public DatabaseMutableTreeNode getDatabaseTreeNode() {
		return databaseTreeNode;
	}

	public void setDatabaseTreeNode(DatabaseMutableTreeNode databaseTreeNode) {
		this.databaseTreeNode = databaseTreeNode;
		
		
	}

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			ComposeSqlDialog dialog = new ComposeSqlDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public ComposeSqlDialog() {
		setBounds(100, 100, 794, 805);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JPanel controlPanel = new JPanel();
			contentPanel.add(controlPanel, BorderLayout.NORTH);
		}
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.WEST);
			{
				databaseTreePanel = new JPanel();
				scrollPane.setViewportView(databaseTreePanel);
				databaseTreePanel.setLayout(new BorderLayout(0, 0));
				{
					databaseTree = new JTree();
					databaseTreePanel.add(databaseTree, BorderLayout.CENTER);
				}
			}
		}
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.EAST);
			{
				columnList = new JList<String>();
				scrollPane.setViewportView(columnList);
			}
		}
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.CENTER);
			{
				editorPane = new JEditorPane();
				scrollPane.setViewportView(editorPane);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				JButton cancelButton = new JButton("Cancel");
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
	}

}
