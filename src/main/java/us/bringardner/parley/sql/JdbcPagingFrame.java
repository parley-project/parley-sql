package us.bringardner.parley.sql;

/*
Java Swing, 2nd Edition
By Marc Loy, Robert Eckstein, Dave Wood, James Elliott, Brian Cole
ISBN: 0-596-00408-7
Publisher: O'Reilly 
 */
// PagingTester.java
//A quick application that demonstrates the PagingModel.
//

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Polygon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;

public class JdbcPagingFrame extends JFrame {

//	private static final System.Logger LOG = System.getLogger(JdbcPagingFrame.class.getName());


	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private PagingModelx pm;

	public JdbcPagingFrame() {
		super("Paged JTable Test");
		setSize(300, 200);
		setDefaultCloseOperation(EXIT_ON_CLOSE);

		pm = new PagingModelx();
		JTable jt = new JTable(pm);

		// Use our own custom scrollpane.
		JScrollPane jsp = PagingModelx.createPagingScrollPaneForTable(jt);
		getContentPane().add(jsp, BorderLayout.CENTER);
	}

	public void setResultSet(ResultSet rs1 ) throws SQLException {
		pm.setResultSet(rs1);
	}

	public static void main(String args[]) {
		JdbcPagingFrame pt = new JdbcPagingFrame();
		pt.setVisible(true);
	}
}
//PagingModel.java
//A larger table model that performs "paging" of its data. This model
//reports a small number of rows (like 100 or so) as a "page" of data. You
//can switch pages to view all of the rows as needed using the pageDown()
//and pageUp() methods. Presumably, access to the other pages of data is
//dictated by other GUI elements such as up/down buttons, or maybe a text
//field that allows you to enter the page number you want to display.
//

class PagingModelx extends AbstractTableModel {

	private static final System.Logger LOG = System.getLogger(PagingModelx.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private int pageSize=5;
	private int max;
	private List<List<Object>> data = new ArrayList<>();
	private String headers[] = new String[0];
	private Class<?> [] types = new Class<?>[0];
	private ResultSet rs;
	private int row=0;

	public PagingModelx() {
	}

	public PagingModelx(int size) {
		pageSize = size;
	}

	public PagingModelx(ResultSet rs) throws SQLException {
		this();
		setResultSet(rs);
	}

	public PagingModelx(ResultSet rs,int size) throws SQLException {
		this(size);
		setResultSet(rs);
	}

	public void setResultSet(ResultSet rs1 ) throws SQLException {
		if( rs != null ) {
			try {
				rs.close();
			} catch (Exception e) {
			}
		}
		rs = rs1;
		max = 0;
		if( rs.last()) {
			max = rs.getRow();
		}
		rs.beforeFirst();

		ResultSetMetaData md = rs.getMetaData();
		headers = new String[md.getColumnCount()];
		types = new Class<?>[headers.length];
		for (int idx = 0; idx < headers.length; idx++) {
			String lb = md.getColumnLabel(idx+1);
			headers[idx] = lb;
			try {
				types[idx] = Class.forName(md.getColumnClassName(idx+1));
			} catch (ClassNotFoundException e) {
				throw new SQLException(e);
			}
		}
		loadPage();
		fireTableStructureChanged();
	}

	// Return values appropriate for the visible table part.
	public int getRowCount() {
		return Math.min(pageSize, max);
	}

	public int getColumnCount() {
		return headers.length;
	}

	// Work only on the visible part of the table.
	public Object getValueAt(int row, int col) {
		Object ret = "";
		if( row < data.size()) {
			List<Object> r = data.get(row);
			if( col < r.size()) {
				ret = r.get(col);
			}
		} else {
			LOG.log(System.Logger.Level.WARNING, "row too large = "+row);
		}

		return ret;
	}

	public String getColumnName(int col) {
		return headers[col];
	}


	public int getPageCount() {
		int ret = (int) Math.ceil((double) max / pageSize);
		return ret;
	}

	// Use this method if you want to know how big the real table is . . . we
	// could also write "getRealValueAt()" if needed.
	public int getRealRowCount() {
		return max;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int s) {
		if (s == pageSize) {
			return;
		}
		int oldPageSize = pageSize;
		pageSize = s;
		int pageOffset = row  / pageSize;
		pageOffset = (oldPageSize * pageOffset) / pageSize;
		fireTableDataChanged();
		/*
		 * if (pageSize < oldPageSize) { fireTableRowsDeleted(pageSize,
		 * oldPageSize - 1); } else { fireTableRowsInserted(oldPageSize,
		 * pageSize - 1); }
		 */
	}

	// Update the page offset and fire a data changed (all rows).
	public void pageDown() throws SQLException {
		if (getPageOffset() < getPageCount() - 1) {
			loadPage();
			fireTableDataChanged();
		}
	}

	private void loadPage() throws SQLException {
		if( row > max ) {
			row = max - pageSize;
		}
		if( row <= 0 ) {
			row = 1;
		}  
		rs.absolute(row);
		data = new ArrayList<>();
		for(int idx=0; idx < pageSize ; idx++) {
			List<Object> list = new ArrayList<>();
			for (int col = 0; col < headers.length; col++) {
				list.add(rs.getObject(col+1));
			}
			data.add(list);
			row++;
			if( !rs.next()) {
				max = row;
				break;
			}
		}
	}

	// Update the page offset and fire a data changed (all rows).
	public void pageUp() throws SQLException {
		row -= (pageSize*2);
		if( row <= 0 ) {
			row = 1;
		}
		loadPage();
		fireTableDataChanged();
	}


	// We provide our own version of a scroll pane that includes
	// the page up and page down buttons by default.
	public static JScrollPane createPagingScrollPaneForTable(JTable jt) {
		final JScrollPane jsp = new JScrollPane(jt);
		TableModel tmodel = jt.getModel();

		// Don't choke if this is called on a regular table . . .
		if (!(tmodel instanceof PagingModelx)) {
			return jsp;
		}

		final PagingModelx model = (PagingModelx) tmodel;
		/*
		ActionMap am = jt.getActionMap();
		if( am != null ) {
			for (Object ac : am.keys()) {
				System.out.println("ac="+ac);

			}
		}
		
		*/
		
		jt.addKeyListener(new KeyListener() {			
			@Override
			public void keyTyped(KeyEvent e) {
				int c = e.getKeyCode();
				LOG.log(System.Logger.Level.DEBUG, "c="+c+" up="+KeyEvent.VK_PAGE_UP+" dn="+KeyEvent.VK_PAGE_DOWN);

				if( c == KeyEvent.VK_PAGE_UP) {
					try {
						model.pageUp();
					} catch (SQLException er) {
						logError(er,jsp);
					}

				} else if( c == KeyEvent.VK_PAGE_DOWN) {
					try {
						model.pageDown();
					} catch (SQLException er) {
						logError(er,jsp);
					}
				}
			}

			@Override
			public void keyReleased(KeyEvent e) {

			}

			@Override
			public void keyPressed(KeyEvent e) {

			}
		});

		// Okay, go ahead and build the real scroll pane

		final JButton upButton = new JButton(new ArrowxIcon(ArrowxIcon.UP));
		//upButton.setEnabled(false); // starts off at 0, so can't go up
		final JButton downButton = new JButton(new ArrowxIcon(ArrowxIcon.DOWN));
		if (model.getPageCount() <= 1) {
			//downButton.setEnabled(false); // One page...can't scroll down
		}

		upButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				try {
					model.pageUp();
				} catch (SQLException e) {
					logError(e,jsp);
				}

				// If we hit the top of the data, disable the up button.
				if (model.getPageOffset() == 0) {
					//upButton.setEnabled(false);
				}
				//downButton.setEnabled(true);
			}
		});

		downButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				try {
					model.pageDown();
				} catch (SQLException e) {
					logError(e,jsp);
				}

				// If we hit the bottom of the data, disable the down button.
				if (model.getPageOffset() == (model.getPageCount() - 1)) {
					//downButton.setEnabled(false);
				}
				//upButton.setEnabled(true);
			}
		});

		// Turn on the scroll bars; otherwise we won't get our corners.
		jsp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		jsp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);

		// Add in the corners (page up/down).
		jsp.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, upButton);
		jsp.setCorner(ScrollPaneConstants.LOWER_RIGHT_CORNER, downButton);

		return jsp;
	}

	protected static void logError(SQLException e, Component jsp) {
		JOptionPane.showMessageDialog(jsp,e.toString(),"Error",JOptionPane.ERROR_MESSAGE);

	}

	protected int getPageOffset() {
		return row / pageSize;
	}
}

//Record.java
//A simple data structure for use with the PagingModel demo.
//



//ArrowIcon.java
//A simple implementation of the Icon interface that can make
//Up and Down arrows.
//

class ArrowxIcon implements Icon {

	public static final int UP = 0;

	public static final int DOWN = 1;

	private int direction;

	private Polygon pagePolygon = new Polygon(new int[] { 2, 4, 4, 10, 10, 2 },
			new int[] { 4, 4, 2, 2, 12, 12 }, 6);

	private int[] arrowX = { 4, 9, 6 };

	private Polygon arrowUpPolygon = new Polygon(arrowX,
			new int[] { 10, 10, 4 }, 3);

	private Polygon arrowDownPolygon = new Polygon(arrowX,
			new int[] { 6, 6, 11 }, 3);

	public ArrowxIcon(int which) {
		direction = which;
	}

	public int getIconWidth() {
		return 14;
	}

	public int getIconHeight() {
		return 14;
	}

	public void paintIcon(Component c, Graphics g, int x, int y) {
		g.setColor(Color.black);
		pagePolygon.translate(x, y);
		g.drawPolygon(pagePolygon);
		pagePolygon.translate(-x, -y);
		if (direction == UP) {
			arrowUpPolygon.translate(x, y);
			g.fillPolygon(arrowUpPolygon);
			arrowUpPolygon.translate(-x, -y);
		} else {
			arrowDownPolygon.translate(x, y);
			g.fillPolygon(arrowDownPolygon);
			arrowDownPolygon.translate(-x, -y);
		}
	}
}
