package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

public class MacroController extends JPanel {



	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public static class SerchAndReplaceMacro {
		long id = System.nanoTime();
		public String target = "";
		public String value = "";

		/** target~value. A line starting \~ has both escaped. */
		@Override
		public String toString() {
			if( target.indexOf('~') >= 0 || SavedText.hasLineBreak(target) || SavedText.hasLineBreak(value)) {
				return "\\~"+SavedText.escape(target)+"~"+SavedText.escape(value);
			}
			return target+"~"+value;
		}
	}

	List<SerchAndReplaceMacro> list  = new ArrayList<>();
	private JTable table;


	AbstractTableModel tmodel = new AbstractTableModel () {

		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
		public String getColumnName(int column) {
			String ret = "";
			switch (column) {
			case 0:ret = "Target";break;
			case 1:ret = "Value";break;
			default:
				break;
			}
			return ret;
		}


		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			Object ret = "";
			if( rowIndex < list.size()) {
				SerchAndReplaceMacro jp = list.get(rowIndex);
				switch (columnIndex) {
				case 0:ret = jp.target;break;
				case 1:ret = jp.value;break;
				default:
					break;
				}
			}
			return ret;
		}

		@Override
		public int getRowCount() {
			return list.size();
		}

		@Override
		public int getColumnCount() {
			int ret = 2;
			return ret;
		}

		@Override
		public boolean isCellEditable(int rowIndex, int columnIndex) {
			return true;
		}

		@Override
		public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
			if( rowIndex < list.size()) {
				SerchAndReplaceMacro jp = list.get(rowIndex);

				switch (columnIndex) {
				case 0:jp.target = aValue.toString();break;
				case 1:jp.value = aValue.toString();break;

				default:
					break;
				}
				fireTableCellUpdated(rowIndex, columnIndex);
			}
		}


	};
	private JCheckBox chckbxEnable;
	private JCheckBox chckbxFreeze;

	public boolean isEnabled() {
		return chckbxEnable.isSelected();
	}


	/**
	 * Create the panel.
	 */
	public MacroController() {
		setLayout(new BorderLayout(0, 0));

		JPanel northPanel = new JPanel();
		add(northPanel, BorderLayout.NORTH);

		JButton btnNew = new JButton("New");
		btnNew.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				list.add(new SerchAndReplaceMacro());
				tmodel.fireTableDataChanged();
				table.repaint();
			}

		});
		
		chckbxFreeze = new JCheckBox("Freeze");
		chckbxFreeze.setToolTipText("when opening files.");
		northPanel.add(chckbxFreeze);
		northPanel.add(btnNew);

		JButton btnClear = new JButton("Clear");
		btnClear.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				list.clear();
				tmodel.fireTableDataChanged();
				table.repaint();
			}
		});
		northPanel.add(btnClear);

		chckbxEnable = new JCheckBox("Enable");
		northPanel.add(chckbxEnable);


		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);
		table = new JTable(tmodel);

		scrollPane.setViewportView(table);



		//  MEnu
		final JPopupMenu pu = new JPopupMenu("Actions");
		JMenuItem i1 = new JMenuItem("Move Up");
		i1.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				moveMacro(table.getSelectedRow(),-1);
			}
		});
		JMenuItem i2 = new JMenuItem("Move Down");
		i2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				moveMacro(table.getSelectedRow(),1);
			}
		});

		JMenuItem i3 = new JMenuItem("Delete");
		i3.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				list.remove(table.getSelectedRow());
				tmodel.fireTableDataChanged();
				table.repaint();

			}
		});

		pu.add(i1);
		pu.add(i2);
		pu.add(i3);
		table.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if( e.getButton() == 3 ) {
					MouseEvent evt = SwingUtilities.convertMouseEvent(e.getComponent(), e, MacroController.this);
					pu.show(MacroController.this, evt.getX(),evt.getY());
				}
			}
		});

	}

	protected void moveMacro(int row, int dir) {

		if( row >=0 && row <= list.size()) {
			SerchAndReplaceMacro p = list.remove(row);
			row += dir;
			if( row < 0 ) {
				//  append
				list.add(p);
			} else if( row > list.size()) {
				// in front
				list.add(0,p);
			} else {
				// at index
				list.add(row,p);
			}

			tmodel.fireTableDataChanged();
			table.repaint();
		}

	}

	/** Takes what is being typed in a cell, even if Enter was not pressed. */
	void stopEditing() {
		if( table.isEditing()) {
			table.getCellEditor().stopCellEditing();
		}
	}

	/** The entries as text, to tell whether they changed.  A cell being edited is left alone. */
	String asText() {
		StringBuilder ret = new StringBuilder();
		for (SerchAndReplaceMacro m : list) {
			ret.append(m).append('\n');
		}
		return ret.toString();
	}

	public SerchAndReplaceMacro[] getMacros() {
		stopEditing();
		return list.toArray(new SerchAndReplaceMacro[list.size()]);
	}

	static public void main(String [] args ) {
		final JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().add(new MacroController());
		frame.pack();

		SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {
				frame.setVisible(true);

			}
		});
	}

	public void clear() {
		list.clear();
		tmodel.fireTableDataChanged();
		table.updateUI();
	}

	public void addMacro(String type, String val) {
		SerchAndReplaceMacro p = new SerchAndReplaceMacro();
		p.target = type;
		p.value = val;
		int sz = list.size();
		list.add(p);
		tmodel.fireTableRowsInserted(sz, sz+1);
		table.updateUI();
	}

	public void addMacro(String line) {
		if( line.startsWith("--")) {
			line = line.substring(2);
		}

		boolean escaped = line.startsWith("\\~");
		if( escaped ) {
			line = line.substring(2);
		}

		// the value may be empty or hold a ~
		String[] parts = line.split("~", 2);
		if( parts.length == 2 ) {
			if( escaped ) {
				addMacro(SavedText.unescape(parts[0]), SavedText.unescape(parts[1]));
			} else {
				addMacro(parts[0], parts[1]);
			}
		}
	}


	public boolean freeze() {
		return chckbxFreeze.isSelected();
	}
}
