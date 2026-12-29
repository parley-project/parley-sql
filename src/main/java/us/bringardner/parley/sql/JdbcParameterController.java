package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class JdbcParameterController extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public enum DATA_TYPE {String,Integer,Long,Decimal,Date,DateTime,Time};

	public static class Parameter {
		//long id = System.nanoTime();
		DATA_TYPE type = DATA_TYPE.String;
		Object value;

		public DATA_TYPE getType() {
			return type;
		}
		public void setType(DATA_TYPE type) {
			this.type = type;
		}
		public Object getValue() {
			return value;
		}
		public void setValue(Object value) {
			this.value = value;
		}
		
		public String toString() {
			// Type~value as it has always been. Type\~value marks an escaped value,
			// for NULL and for text with line breaks.
			if( value == null ) {
				return type+"\\~\\0";
			}
			String text = objectToString(type, value);
			return SavedText.hasLineBreak(text) ? type+"\\~"+SavedText.escape(text) : type+"~"+text;
		}
	}

	public static ThreadSafeDateFormat dateFmt = new ThreadSafeDateFormat("MM/dd/yyyy");
	public static ThreadSafeDateFormat dateTimeFmt = new ThreadSafeDateFormat("MM/dd/yyyy HH:mm:ss.SSS");
	public static ThreadSafeDateFormat timeFmt = new ThreadSafeDateFormat("HH:mm:ss.SSS");
	private static final ThreadSafeDateFormat dateTimeSecondsFmt = new ThreadSafeDateFormat("MM/dd/yyyy HH:mm:ss");
	private static final ThreadSafeDateFormat timeSecondsFmt = new ThreadSafeDateFormat("HH:mm:ss");


	/** Shown where a parameter has no value yet; it is sent as NULL. */
	private static final String EMPTY_VALUE = "double-click to enter";

	List<Parameter> list  = new ArrayList<>();
	private JTable table;

	public static Date objectToDate(Object value) {
		Date ret = null;
		if( value == null ) {
			ret = new Date();
		} else {
			if (value instanceof Date) {
				ret = (Date)value;
			} else {
				//String str = value.toString();
				//  just set top a date
				ret = new Date();
			}
		}
		return ret;
	}


	private DefaultTableModel tmodel = new DefaultTableModel() {


		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;


		@Override
		public boolean isCellEditable(int row, int column) {
			return true;
		}

		@Override
		public int getColumnCount() {
			return 2;
		}

		@Override
		public String getColumnName(int column) {
			if( column == 0 ) {
				return "Type";
			} else {
				return "Value";
			}
		}

		@Override
		public int getRowCount() {
			return list.size();
		}

		@Override
		public Object getValueAt(int row, int column) {
			Object ret = "";
			if( row < list.size() ) {
				Parameter p = list.get(row);
				if(column == 0 ) {
					ret = p.type;
				} else {
					ret = p.value;
				}
			}

			return ret;
		}

		@Override
		public void setValueAt(Object aValue, int row, int column) {
			if( row < list.size() ) {
				Parameter p = list.get(row);
				if( column == 0) {
					p.type = DATA_TYPE.valueOf(aValue.toString());
				} else {
					switch (p.type) {
					case Date:
					case DateTime:
					case Time: p.value = toDateValue(p.type, aValue);
					break;
					case String: p.value=aValue.toString();
					break;
					case Integer:
					case Long:
					case Decimal: p.value = toNumber(p.type, aValue);
					break;
					default:
						p.value = aValue;
						break;
					}
				}
			}

		}


	};

	private JLabel helpLabel;



	/**
	 * Create the panel.
	 */
	public JdbcParameterController() {
		setLayout(new BorderLayout(0, 0));

		JPanel northPanel = new JPanel();
		add(northPanel, BorderLayout.NORTH);

		JButton btnNew = new JButton("New");
		btnNew.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				list.add(new Parameter());
				tmodel.fireTableDataChanged();
				// point at the new value: it is selected, so it can just be typed
				table.changeSelection(list.size()-1, 1, false, false);
				table.requestFocusInWindow();
			}

		});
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

		helpLabel = new JLabel("");
		northPanel.add(helpLabel);


		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);
		table = new JTable(tmodel);
		// not every look and feel draws the lines, and without them an empty cell can't be seen
		table.setShowGrid(true);
		table.setGridColor(Color.LIGHT_GRAY);

		JComboBox<DATA_TYPE> dataType = new JComboBox<DATA_TYPE>(DATA_TYPE.values());

		table.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(dataType){
			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;
			private int row;

			@Override
			public boolean stopCellEditing() {
				DATA_TYPE type = DATA_TYPE.valueOf(getCellEditorValue().toString());
				Parameter p = list.get(row);
				if( p.type != type) {
					p.type = type;
				}

				return super.stopCellEditing();
			}

			@Override
			public Component getTableCellEditorComponent(JTable table,Object value, boolean isSelected, int row, int column) {
				this.row = row;
				return super.getTableCellEditorComponent(table, value, isSelected, row, column);
			}
		});

		table.getColumnModel().getColumn(0).setCellRenderer(new TableCellRenderer() {
			JLabel label = new JLabel();
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				if( value == null ) {
					label.setText("");
				} else {
					label.setText(value.toString());
				}
				// the label isn't in the window, so it doesn't follow a change of theme by itself
				label.setForeground(table.getForeground());
				return label;
			}
		});
		table.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(new JTextField()){
			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;
			DateFieldEditor editor = new DateFieldEditor();
			boolean editingDate;
			int row;

			@Override
			public Object getCellEditorValue() {
				Object ret = super.getCellEditorValue();;
				if( editingDate) {
					ret= editor.getDate();
				} 
				if( row < list.size()) {
					list.get(row).setValue(ret);
				}
				return ret;
			}

			@Override
			public Component getTableCellEditorComponent(JTable table,Object value, boolean isSelected, int row, int column) {
				this.row = row;
				Component ret = super.getTableCellEditorComponent(table, value, isSelected, row, column);
				editingDate = false;
				if( column == 1 && row < list.size()) {
					Parameter p = list.get(row);
					//System.out.println("row="+row+" typ="+p.type);
					switch (p.type) {
					case Date:
					case DateTime:
					case Time:
						editor.setValue(p.type, objectToDate(value));
						editingDate = true;
						ret = editor;
						break;
					default:
						break;
					}

				} 

				return ret;
			}

		});


		// the default renderer shows which cell is selected
		table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,boolean isSelected, boolean hasFocus, int row, int column) {
				String text = "";
				if( value instanceof Date ) {
					Date date = (Date) value;
					switch (list.get(row).type) {
					case Date:
						text = dateFmt.format(date);
						break;
					case DateTime:
						text = dateTimeFmt.format(date);
						break;
					case Time:
						text = timeFmt.format(date);
						break;

					default:
						break;
					}
				} else if (value instanceof BigDecimal) {
					text = ((BigDecimal) value).toPlainString();
				} else if( value != null ) {
					text = value.toString();
				}
				boolean empty = value == null || "".equals(value);
				super.getTableCellRendererComponent(table, empty ? EMPTY_VALUE : text, isSelected, hasFocus, row, column);
				if( !isSelected ) {
					setForeground(empty ? Color.GRAY : table.getForeground());
				}
				return this;
			}
		});
		scrollPane.setViewportView(table);



		//  MEnu
		final JPopupMenu pu = new JPopupMenu("Actions");
		JMenuItem i1 = new JMenuItem("Move Up");
		i1.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				moveParameter(table.getSelectedRow(),-1);
			}
		});
		JMenuItem i2 = new JMenuItem("Move Down");
		i2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				moveParameter(table.getSelectedRow(),1);
			}
		});

		JMenuItem i3 = new JMenuItem("Delete");
		i3.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
				if( row >=0 ) {
					list.remove(row);
					tmodel.fireTableDataChanged();
					table.repaint();
				}
			}
		});

		pu.add(i1);
		pu.add(i2);
		pu.add(i3);
		table.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if( e.getButton() == 3 ) {
					MouseEvent evt = SwingUtilities.convertMouseEvent(e.getComponent(), e, JdbcParameterController.this);
					pu.show(JdbcParameterController.this, evt.getX(),evt.getY());
				}
			}
		});

	}

	/**
	 * The value as an Integer, Long or BigDecimal (what production code would use).
	 * Blank is null.  What can't be read is returned as it was, never replaced by
	 * another number, so that it can be shown, saved and reported.
	 */
	static Object toNumber(DATA_TYPE type, Object value) {
		if( value == null ) {
			return null;
		}
		String text = value.toString().trim();
		if( text.isEmpty() || text.equals("null")) {
			return null;
		}
		try {
			switch (type) {
			case Integer: return java.lang.Integer.valueOf(text);
			case Long: return java.lang.Long.valueOf(text);
			case Decimal: return new BigDecimal(text);
			default: return value;
			}
		} catch (NumberFormatException e) {
			return value;
		}
	}

	private static ThreadSafeDateFormat formatFor(DATA_TYPE type) {
		return type == DATA_TYPE.Date ? dateFmt : type == DATA_TYPE.DateTime ? dateTimeFmt : timeFmt;
	}

	/**
	 * The value as a date, for the Date, DateTime and Time types.  Blank is null.
	 * What can't be read is returned as it was, never replaced by another date.
	 */
	static Object toDateValue(DATA_TYPE type, Object value) {
		if( value == null || value instanceof java.util.Date ) {
			return value;
		}
		String text = value.toString().trim();
		if( text.isEmpty() || text.equals("null")) {
			return null;
		}
		java.util.Date ret = formatFor(type).parseExactly(text);
		if( ret == null && type == DATA_TYPE.DateTime ) {
			// the milliseconds may be left off
			ret = dateTimeSecondsFmt.parseExactly(text);
		} else if( ret == null && type == DATA_TYPE.Time ) {
			ret = timeSecondsFmt.parseExactly(text);
		}
		return ret == null ? value : ret;
	}

	/**
	 * What is wrong with the first of these parameters that can't be sent, or null if
	 * there is nothing wrong.
	 *
	 * @param count how many of them the statement uses
	 */
	static String problem(Parameter[] params, int count) {
		for(int idx=0; idx < params.length && idx < count; idx++ ) {
			DATA_TYPE type = params[idx].type;
			Object value = params[idx].value;
			if( value == null || type == DATA_TYPE.String ) {
				continue;
			}
			boolean number = type == DATA_TYPE.Integer || type == DATA_TYPE.Long || type == DATA_TYPE.Decimal;
			// what could be read is a Number or a Date by now
			if( number ? !(value instanceof Number) : !(value instanceof java.util.Date)) {
				String format = number ? "" : " ("+formatFor(type).pattern()+")";
				return "Parameter "+(idx+1)+": '"+value+"' is not a valid "+type+format;
			}
		}
		return null;
	}

	protected void moveParameter(int row, int dir) {

		if( row >=0 && row <= list.size()) {
			Parameter p = list.remove(row);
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

	/** The parameters as text, to tell whether they changed.  A cell being edited is left alone. */
	String asText() {
		StringBuilder ret = new StringBuilder();
		for (Parameter p : list) {
			ret.append(p).append('\n');
		}
		return ret.toString();
	}

	public Parameter[] getParameters() {
		stopEditing();

		Parameter[] ret = new Parameter[list.size()];

		for (int idx=0; idx < ret.length; idx++) {
			Parameter pp = list.get(idx);
			ret[idx] = new Parameter();
			ret[idx].type = pp.type;
			ret[idx].value = pp.value;

			switch (pp.type) {
			case Date:
			case DateTime:
			case Time: ret[idx].value = toSqlDate(pp.type, toDateValue(pp.type, pp.value));
			break;
			case String: ret[idx].value = pp.value == null ? null : pp.value.toString();
			break;
			case Integer:
			case Long:
			case Decimal: ret[idx].value = toNumber(pp.type, pp.value);
			break;

			default:
				break;
			}
		}
		return ret;
	}

	/** The java.sql type for a date; anything else is left alone. */
	private static Object toSqlDate(DATA_TYPE type, Object value) {
		if( !(value instanceof java.util.Date)) {
			return value;
		}
		long time = ((java.util.Date) value).getTime();
		switch (type) {
		case Date: return new java.sql.Date(time);
		case DateTime: return new java.sql.Timestamp(time);
		default: return new java.sql.Time(time);
		}
	}

	static public void main(String [] args ) {
		final JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().add(new JdbcParameterController());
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

	public void addParameter(String type, String val) {
		Parameter p = new Parameter();
		p.type = DATA_TYPE.valueOf(type);
		if(p.type == null) {
			throw new IllegalAccessError();
		}
		p.value = stringToObject(p.type,val);
		int sz = list.size();
		list.add(p);
		tmodel.fireTableRowsInserted(sz, sz+1);
		table.updateUI();
	}

	public static String objectToString(DATA_TYPE type, Object val) {
		String ret = null;
		switch (type) {
		case Date:
		case DateTime:
		case Time:
			// text that couldn't be read is kept as it is
			ret = val instanceof java.util.Date ? formatFor(type).format((java.util.Date) val) : ""+val;
			break;

		case Decimal:
			// without an exponent, as it was typed
			ret = val instanceof BigDecimal ? ((BigDecimal) val).toPlainString() : ""+val;
			break;

		default:
			ret = ""+val;
			break;
		}
		
		return ret;
	}
	
	public static Object stringToObject(DATA_TYPE type, String val) {
		Object ret = val;
		if( val != null ) {
			switch (type) {
			case Date:
			case DateTime:
			case Time:
				ret = toDateValue(type, val);
				break;
			case Integer:
			case Long:
			case Decimal:
				ret = toNumber(type, val);
				break;

			default:
				break;
			}
		}
		return ret;
		}

		public void addParameter(String line) {
			if( line.startsWith("--")) {
				line = line.substring(2);
			}

			// the value may be empty or hold a ~
			String[] parts = line.split("~", 2);
			if( parts.length == 2) {
				String type = parts[0];
				String value = parts[1];
				if( type.endsWith("\\")) {
					type = type.substring(0, type.length()-1);
					value = value.equals("\\0") ? null : SavedText.unescape(value);
				}
				for (DATA_TYPE known : DATA_TYPE.values()) {
					if( known.name().equals(type)) {
						addParameter(type, value);
					}
				}
			}

		}
	}
