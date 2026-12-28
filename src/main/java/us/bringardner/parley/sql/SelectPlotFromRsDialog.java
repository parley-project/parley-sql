package us.bringardner.parley.sql;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.AbstractCellEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;

import us.bringardner.parley.sql.ParleySqlApplication.PlotContext;
import us.bringardner.parley.sql.PlotDialog.ChartType;

public class SelectPlotFromRsDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private static String query = "\n"
			+ "SELECT  concat(\n"
			+ "		\n"
			+ "		HomeAutomation.device.name,\n"
			+ "		\n"
			+ "		\n"
			+ "		'(',\n"
			+ "		HomeAutomation.electric_usage.channelNum,\n"
			+ "		')',\n"
			+ "		 (\n"
			+ "			select ifnull( HomeAutomation.channel.name ,'')\n"
			+ "			from HomeAutomation.channel\n"
			+ "			where HomeAutomation.channel.deviceGid = HomeAutomation.electric_usage.deviceGid\n"
			+ "				and HomeAutomation.channel.channelNum = HomeAutomation.electric_usage.channelNum\n"
			+ "		)\n"
			+ "	) as deviceName,\n"
			+ "	(HomeAutomation.electric_usage.date_time) as dt,\n"
			+ "	((amount)) as amount\n"
			+ "	\n"
			+ "FROM HomeAutomation.electric_usage,HomeAutomation.device\n"
			+ "where  HomeAutomation.device.deviceGid  = HomeAutomation.electric_usage.deviceGid\n"
			+ "	and HomeAutomation.electric_usage.scaleid = 2\n"
			+ "	and HomeAutomation.electric_usage.amount > 0\n"
			+ "	and HomeAutomation.electric_usage.date_time = timestamp('2024-03-12 00:00:00') \n"
			+ "	and HomeAutomation.electric_usage.channelNum != '1,2,3'\n"
			+ "		\n"
			+ "group by \n"
			+ "		HomeAutomation.electric_usage.date_time,\n"
			+ "		HomeAutomation.electric_usage.deviceGid,		\n"
			+ "		HomeAutomation.electric_usage.channelNum\n"
			+ "		\n"
			+ "		";
	private JTable table;
	enum FieldType {
		SelectOne("SelectOne"), NameField("Series name"), DataField("Values"), YAxisField("Bottom axis (X)");

		private final String label;

		FieldType(String label) {
			this.label = label;
		}

		@Override
		public String toString() {
			return label;
		}
	}
	
	private class FieldElement {
		JComboBox<FieldType> comboBox2 = new JComboBox<FieldType>(new DefaultComboBoxModel<FieldType>(FieldType.values()));
		String name;
		String typeName;
		
		
		
		public FieldElement(String name, String typeName) {			
			this.name = name;
			this.typeName = typeName;
		}
		
	}
	
	private FieldElement [] fields = new FieldElement[0];
	private JComboBox<ChartType> chartTypeComboBox = new JComboBox<ChartType>();
	
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			SelectPlotFromRsDialog dialog = new SelectPlotFromRsDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/test?serverTimezone=EST&useSSL=false&autoReconnect=true", "user", System.getenv("JDBCTOOL_TEST_PASSWORD"));
			Statement stmt = con.createStatement();
			ResultSet rs = stmt.executeQuery(query);			
			PlotContext res = dialog.showDialog(rs);
			System.out.println("res="+res);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	DefaultTableModel model = new DefaultTableModel() {
		private static final long serialVersionUID = 1L;

		
		
		
		public int getColumnCount() {
			return 3;
		};
		
		public java.lang.Class<?> getColumnClass(int columnIndex) {
			Class<?> ret = String.class;
			if( columnIndex == 2) {
				ret = FieldType.class;
			}
			return  ret;
		};
		
		public String getColumnName(int column) {
			String ret = null;
			
			switch (column) {
			case 0:ret = "Field Name";break;
			case 1:ret = "Data Type";break;
			case 2:ret = "Chart Element";break;
			
			default:
				throw new IllegalArgumentException("Unexpected value: " + column);
			}
			
			return ret;
		};
		
		public int getRowCount() {
			return fields.length;
		};
		
		public Object getValueAt(int row, int column) {
			Object ret = null;
			switch (column) {
			case 0:ret = fields[row].name;break;
			case 1:ret = fields[row].typeName;break;
			case 2:ret = fields[row].comboBox2.getSelectedItem();break;
			
			default:
				throw new IllegalArgumentException("Unexpected value: " + column);
			}
			
			return ret;
		};
		
		@Override
		public boolean isCellEditable(int row, int column) {			
			return column==2?true:false;
		}
		
		public void setValueAt(Object aValue, int row, int column) {
			if( column == 2) {
				if (aValue instanceof FieldType) {
					FieldType ft = (FieldType) aValue;
					fields[row].comboBox2.setSelectedItem(ft);					
					//System.out.println("Set value="+ft);
				}
			}
		};
	};
	
	public class FieldTypeNodeEditor extends AbstractCellEditor implements	 TableCellEditor{
		private static final long serialVersionUID = 1L;
		
		JComboBox<FieldType> comboBox1 = new JComboBox<FieldType>(new DefaultComboBoxModel<FieldType>(FieldType.values()));
		
		@Override
		public Object getCellEditorValue() {
			return comboBox1.getSelectedItem();
		}

		@Override
		public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,int column) {
			comboBox1 = fields[row].comboBox2;
			comboBox1.setSelectedItem(value);
			
			//System.out.println("getTableCellEditorComponent value="+value);
			
			
			return comboBox1;
		}
		
		
	}
	
	private boolean accepted;
	
	
	/**
	 * Create the dialog.
	 */
	public SelectPlotFromRsDialog() {
		setBounds(100, 100, 450, 300);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane);
			{
				table = new JTable(model);
				table.setDefaultEditor(FieldType.class, new FieldTypeNodeEditor());
				scrollPane.setViewportView(table);
			}
		}
		{
			JPanel panel = new JPanel();
			contentPanel.add(panel, BorderLayout.NORTH);
			{				
				chartTypeComboBox.setModel(new DefaultComboBoxModel<ChartType>(ChartType.values()));
				panel.add(chartTypeComboBox);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.CENTER));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						String missing = missingRoles();
						if( missing != null ) {
							JOptionPane.showMessageDialog(SelectPlotFromRsDialog.this,
									"Set Chart Element to "+missing+".", "Cannot draw the chart",
									JOptionPane.INFORMATION_MESSAGE);
							return;
						}
						accepted = true;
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
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
			
		}
	}
	
	/** The roles still needed before a chart can be drawn, or null if there are none */
	private String missingRoles() {
		List<String> missing = new ArrayList<>();
		for (FieldType needed : new FieldType[] {FieldType.DataField, FieldType.YAxisField}) {
			boolean found = false;
			for (FieldElement field : fields) {
				found |= field.comboBox2.getSelectedItem() == needed;
			}
			if( !found ) {
				missing.add("\""+needed+"\" for one column");
			}
		}
		return missing.isEmpty() ? null : String.join(" and ", missing);
	}

	/**
	 * A first guess at what each column is for, given their java.sql.Types:
	 * the first text column names the series, the last number is the values,
	 * and the bottom axis is the first date or else the first other number.
	 */
	static FieldType[] guessRoles(int[] sqlTypes) {
		int text = -1;
		int date = -1;
		int values = -1;
		for (int idx = 0; idx < sqlTypes.length; idx++) {
			if( isText(sqlTypes[idx]) && text < 0 ) {
				text = idx;
			} else if( isDate(sqlTypes[idx]) && date < 0 ) {
				date = idx;
			} else if( isNumber(sqlTypes[idx])) {
				values = idx;
			}
		}
		int axis = date;
		for (int idx = 0; axis < 0 && idx < sqlTypes.length; idx++) {
			if( idx != values && isNumber(sqlTypes[idx])) {
				axis = idx;
			}
		}

		FieldType[] ret = new FieldType[sqlTypes.length];
		Arrays.fill(ret, FieldType.SelectOne);
		if( text >= 0 ) {
			ret[text] = FieldType.NameField;
		}
		if( values >= 0 ) {
			ret[values] = FieldType.DataField;
		}
		if( axis >= 0 ) {
			ret[axis] = FieldType.YAxisField;
		}
		return ret;
	}

	private static boolean isText(int type) {
		switch (type) {
		case Types.CHAR: case Types.VARCHAR: case Types.LONGVARCHAR:
		case Types.NCHAR: case Types.NVARCHAR: case Types.LONGNVARCHAR:
			return true;
		default:
			return false;
		}
	}

	private static boolean isDate(int type) {
		switch (type) {
		case Types.DATE: case Types.TIME: case Types.TIMESTAMP:
		case Types.TIME_WITH_TIMEZONE: case Types.TIMESTAMP_WITH_TIMEZONE:
			return true;
		default:
			return false;
		}
	}

	private static boolean isNumber(int type) {
		switch (type) {
		case Types.TINYINT: case Types.SMALLINT: case Types.INTEGER: case Types.BIGINT:
		case Types.FLOAT: case Types.REAL: case Types.DOUBLE:
		case Types.NUMERIC: case Types.DECIMAL:
			return true;
		default:
			return false;
		}
	}

	@SuppressWarnings("incomplete-switch")
	public PlotContext showDialog(ResultSet rs) throws SQLException {
		PlotContext ret = null;
		ResultSetMetaData md = rs.getMetaData();
		int size = md.getColumnCount();
		fields = new FieldElement[size];
		
		for(int idx=0; idx < size; idx++ ) {
			String name = md.getColumnName(idx+1);
			if( name == null || name.isBlank()) {
				name = md.getColumnName(idx+1);
				if( name == null || name.isBlank()) {
					name = "Column "+idx;
				}				
			}
			fields[idx] = new FieldElement(name,md.getColumnTypeName(idx+1));			
		}
		int[] sqlTypes = new int[size];
		for(int idx=0; idx < size; idx++ ) {
			sqlTypes[idx] = md.getColumnType(idx+1);
		}
		FieldType[] guess = guessRoles(sqlTypes);
		for(int idx=0; idx < size; idx++ ) {
			fields[idx].comboBox2.setSelectedItem(guess[idx]);
		}
		
		setModal(true);
		setVisible(true);
		
		ret = new PlotContext();
		ret.type = (ChartType) chartTypeComboBox.getSelectedItem();
		
		for (int idx = 0; idx < fields.length; idx++) {
			FieldType ft = (FieldType) fields[idx].comboBox2.getSelectedItem();
			switch (ft) {
			case NameField:ret.name = fields[idx].name;break;
			case DataField:ret.data = fields[idx].name;break;
			case YAxisField:ret.yaxis = fields[idx].name;break;
			
			}
		}
		
		if( !accepted || ret.data == null || ret.yaxis == null ) {
			//System.out.println("name="+ret.name+" d="+ret.data+" y="+ret.yaxis);
			ret = null;
		}
		
		return ret;
	}

}
