package us.bringardner.parley.sql.config;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;

public class JarFileListDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JTable table;
	private List<JarFile> jars = new ArrayList<>();
	

	private AbstractTableModel tmodel = new AbstractTableModel() {


		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			Object ret = "";
			if( jars != null ) {
				if( rowIndex < jars.size()) {
					if(columnIndex == 0) {
						ret = jars.get(rowIndex).getName();
					} else {
						ret = jars.get(rowIndex).getDriver();
					}
				}
			} 

			return ret;
		}

		@Override
		public int getRowCount() {
			return jars == null ? 0:jars.size();
		}

		@Override
		public int getColumnCount() {
			return 2;
		}

		@Override
		public String getColumnName(int column) {
			String ret = "Name";
			if( column > 0 ) {
				ret = "Drivers";
			}
			return ret;
		}
	};
	protected boolean cancel=false;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			JarFileListDialog dialog = new JarFileListDialog();
			dialog.setDefaultCloseOperation(JDialog.EXIT_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public JarFileListDialog() {
		setSize(400, 400);
		setModal(true);
		// the window's close button is a cancel, not an OK
		addWindowListener(new java.awt.event.WindowAdapter() {
			@Override
			public void windowClosing(java.awt.event.WindowEvent e) {
				cancel = true;
			}
		});
		setLocationRelativeTo(null);
		//setAlwaysOnTop(true);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JPanel panel = new JPanel();
			contentPanel.add(panel, BorderLayout.NORTH);
			{
				JButton btnAdd = new JButton("Add");
				btnAdd.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						actionAdd();
					}
				});
				panel.add(btnAdd);
			}
		}
		{
			final JPopupMenu pu = new JPopupMenu("Actions");
			JMenuItem i1 = new JMenuItem("Edit");
			i1.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					actionEdit();
				}
			});
			pu.add(i1);

			JMenuItem i2 = new JMenuItem("Delete");
			i2.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					actionDelete();
				}
			});

			pu.add(i2);
			

			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.CENTER);
			{
				table = new JTable(tmodel);
				table.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						if( e.getButton() == MouseEvent.BUTTON3) {
							MouseEvent evt = SwingUtilities.convertMouseEvent(e.getComponent(), e, JarFileListDialog.this);
							pu.show(JarFileListDialog.this, evt.getX(),evt.getY());
						}
					}
				});
				scrollPane.setViewportView(table);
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

	protected void actionEdit() {
		int row = table.getSelectedRow();
		if( row >=0 && row < jars.size()) {
			JarFile cnf = jars.get(row);
			JarFileDialog dialog = new JarFileDialog();
			
			dialog.showDialog(cnf);
			if( !dialog.isCancel()) {
				cnf = dialog.getJarFile();
				jars.remove(row);
				jars.add(row,cnf);
			}	
			tmodel.fireTableDataChanged();
		}
		
	}

	protected void actionDelete() {
		int row = table.getSelectedRow();
		if( row >=0 && row < jars.size()) {
			jars.remove(row);
			tmodel.fireTableDataChanged();
		}

	}

	protected void actionAdd() {
		JarFileDialog dialog = new JarFileDialog();
		dialog.showDialog();
		if( !dialog.isCancel()) {
			addJar(dialog.getJarFile());
		}
	}


	public void setJars(List<JarFile> list ) {
		for (JarFile ej : list) {
			addJar(ej);
		}
	}
	
	public void addJar(JarFile config) {
		if( !contains(config)) {
			jars.add(config);
			tmodel.fireTableDataChanged();
		}
	}
	
	public List<JarFile> getJars() {
		return jars;
	}
	
	private boolean contains(JarFile config) {
		String name = config.getName();
		for (JarFile jar : jars) {
			if( jar.equals(name)) {
				return true;
			}
		}
		return false;
	}

	
	public boolean isCancel() {
		return cancel;
	}
	
}
