package us.bringardner.parley.sql;

import java.awt.Rectangle;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;

public class PagingModel extends AbstractTableModel {

	private static final System.Logger LOG = System.getLogger(PagingModel.class.getName());

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public interface PagingListener {
		void startLodaing(int page, int max, int row, int pageSize);
		void endLoading(int page, int max, int start, int end);
	}



	private JTable table;
	private int pageSize=200;
	// State below is written by query/page worker threads and read by the event thread
	private volatile int max;
	private volatile List<List<Object>> data = new ArrayList<>();
	private volatile String headers[] = new String[0];
	private volatile Class<?> [] types = new Class<?>[0];
	private volatile ResultSet rs;
	private volatile int page;
	private volatile int pages;
	// rows the statement was limited to (0 = unlimited) and whether the result hit that limit
	// guards every use of the ResultSet cursor (position and reads)
	private final Object cursorLock = new Object();
	private volatile int loadGeneration;
	private volatile int rowLimit;
	private volatile boolean truncated;


	private PagingListener listner ;
	private JButton upButton;
	private JButton downButton;

	public PagingModel() {
	}

	public PagingModel(int size) throws SQLException {
		setPageSize(size);
	}



	public ResultSet getResultSet() {
		return rs;
	}

	/** Lock to hold while using the cursor of {@link #getResultSet()} outside this class. */
	public Object getCursorLock() {
		return cursorLock;
	}

	/**
	 * Closes the result and the statement that made it. The model keeps both open,
	 * for paging, until the result is replaced or this is called.
	 */
	public void close() {
		synchronized (cursorLock) {
			loadGeneration++;
			closeResult();
		}
	}

	// call while holding cursorLock
	private void closeResult() {
		if( rs == null ) {
			return;
		}
		Statement statement = null;
		try {
			statement = rs.getStatement();
		} catch (Exception e) {
		}
		try {
			rs.close();
		} catch (Exception e) {
		}
		try {
			if( statement != null ) {
				statement.close();
			}
		} catch (Exception e) {
		}
		rs = null;
	}

	public void setResultSet(ResultSet rs1, int[] colWidths ) throws SQLException {
		synchronized (cursorLock) {
			setResultSet0(rs1, colWidths);
		}
	}

	private void setResultSet0(ResultSet rs1, int[] colWidths ) throws SQLException {
		if( rs != rs1 ) {
			closeResult();
		}
		rs = rs1;
		max = page= pages = 0;
		truncated = false;

		if( rs.last()) {
			max = rs.getRow();
			truncated = rowLimit > 0 && max >= rowLimit;
			pages = max / pageSize;
			if( max % pageSize != 0 ) {
				pages++;
			}
		}

		if( max == 0 ) {
			headers = new String[1];
			
			headers[0] = "No Data returned";
			types = new Class<?>[headers.length];
			types[0] = String.class;
			// replace rather than clear: the event thread may be iterating the old list
			data = new ArrayList<>();
			if( listner != null ) {
				listner.endLoading(0,0,0,0);
			}
		} else {
			rs.beforeFirst();

			ResultSetMetaData md = rs.getMetaData();
			headers = new String[md.getColumnCount()+1];
			headers[0] = "Row";
			types = new Class<?>[headers.length+1];
			types[0] = Integer.class;			
			if( colWidths == null || colWidths.length != headers.length) {
				colWidths = new int[headers.length];
			}
			
			for (int idx = 1; idx < headers.length; idx++) {
				String lb = md.getColumnLabel(idx);
				headers[idx] = lb;				
				String clsName = md.getColumnClassName(idx);
				try {
					types[idx] = BinaryValue.columnClass(Class.forName(clsName));
				} catch (ClassNotFoundException e) {
					types[idx] = String.class;
				}
			}

			loadPage(colWidths);

			if( max <= pageSize ) {
				try {
					//rs.close();
					SwingUtilities.invokeLater(new Runnable() {

						@Override
						public void run() {
							downButton.setEnabled(false);
							upButton.setEnabled(false);
						}
					});
				} catch (Exception e) {

				}
			} 

		}

	}

	// Return values appropriate for the visible table part.
	public int getRowCount() {
		return Math.min(pageSize, data.size());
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
			LOG.log(System.Logger.Level.WARNING, "row too high = "+row+" size = "+data.size());
		}

		return ret;
	}

	@Override
	public Class<?> getColumnClass(int columnIndex) {
		if( columnIndex < types.length) {
			return types[columnIndex];
		} else {
			LOG.log(System.Logger.Level.WARNING, "bad idx in getColumnClass col="+columnIndex+" size="+types.length);
			return String.class;
		}
	}

	public String getColumnName(int col) {
		return headers[col];
	}


	public int getPageCount() {
		return pages;
	}

	// Use this method if you want to know how big the real table is . . . we
	// could also write "getRealValueAt()" if needed.
	public int getRealRowCount() {
		return max;
	}

	public void setRowLimit(int rowLimit) {
		this.rowLimit = rowLimit;
	}

	/** True when the query returned exactly the row limit, so more rows may exist. */
	public boolean isTruncated() {
		return truncated;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int s) throws SQLException {
		// a page holds at least one row; anything less would divide by zero
		if (s < 1 || s == pageSize) {
			return;
		}
		boolean loadPage = s > pageSize;
		loadPage = true;
		int row = page * pageSize;

		pageSize = s;
		pages = max / pageSize;
		if( max % pageSize != 0 ) {
			pages++;
		}

		//  calculate the new page offset 
		page = row / pageSize;
		if( loadPage ) {
			loadPage(null);
		} else {
			fireTableDataChanged();
		}

	}

	// Update the page offset and fire a data changed (all rows).
	public void pageToEnd() throws SQLException {
		if( page != pages-1) {
			page = pages-1;
			loadPage(null);
		}
	}

	public void pageToStart() throws SQLException {
		if( page > 0 ) {
			page = 0;
			loadPage(null);
		}
	}


	// Update the page offset and fire a data changed (all rows).
	public void pageDown() throws SQLException {
		if (page < pages-1) {
			if( ++page >= pages) {
				page = pages-1;
			}
			loadPage(null);
		}
	}

	private synchronized void loadPage(final int[] widths) throws SQLException {


		if( table == null ) {
			return;
		}
		SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {
				table.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
			}
		});

		int row = page*pageSize;
		if( row > max ) {
			row = max - pageSize;
		}
		if( row < 0 ) {
			row = 0;
		} 

		if( listner != null && max >0) {
			listner.startLodaing(page,max,row,pageSize);
		}
		//  I'm using a point to access two values in a sub class (must be final)
		final Point point = new Point();
		point.x = row;
		final int rr = row;
		// A page read is only worth doing if no newer request has been made and the result set is still current.
		final ResultSet myRs = rs;
		final int generation = ++loadGeneration;
		final int pgSize = pageSize;
		final int myMax = max;
		final String[] myHeaders = headers;

		// All cursor movement happens on the serial thread under cursorLock, so concurrent
		// page requests (or a new result set) can't move the cursor out from under a read.
		Background.runSerial(new Runnable() {

			@Override
			public void run() {
				if( generation != loadGeneration ) {
					// superseded; the newer request will update the table and reset the cursor
					return;
				}
				try {
					if( myRs == null || myRs != rs ) {
						return;
					}
					final List<List<Object>> da = new ArrayList<>();
					synchronized (cursorLock) {
						//  Annoying , jdbc starts at 1 instead of 0
						myRs.absolute(rr+1);
						int r = rr;
						int maxRow = myMax - rr;

						for(int idx=0; idx < pgSize && idx < maxRow; idx++) {
							List<Object> list = new ArrayList<>();
							list.add( myRs.getRow());
							for (int col = 1; col < myHeaders.length; col++) {

								Object val = BinaryValue.of(myRs.getObject(col));
								list.add(val);
								if( widths != null ) {
									if (val instanceof String) {
										int w = widths[col];
										int s = ((String) val).length();
										if( w == 0 ) {
											widths[col]=s;
										} else {
											widths[col]= (s+w)/2;
										}
									}
								}
							}
							da.add(list);
							r++;
							if( !myRs.next()) {
								break;
							}
						}
						point.y = r;
					}

					SwingUtilities.invokeLater(new Runnable() {

						@Override
						public void run() {
							// a page read for a result that has since been replaced is ignored
							if( myRs == rs ) {
								data = da;
							}
							fireTableDataChanged();
						}
					});
				} catch(final Throwable e) {
					SwingUtilities.invokeLater(new Runnable() {

						@Override
						public void run() {
							fireTableDataChanged();
							JOptionPane.showMessageDialog(null,e.toString()+" row="+point.x,"Error",JOptionPane.ERROR_MESSAGE);
						}
					});
				} finally {
					SwingUtilities.invokeLater(new Runnable() {

						@Override
						public void run() {
							table.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.DEFAULT_CURSOR));
							if( listner != null ) {
								listner.endLoading(page+1,max,point.x,point.y);
							}

							// start with both enabled
							downButton.setEnabled(true);
							upButton.setEnabled(true);

						}
					});
				}

			}
		});

	}

	// Update the page offset and fire a data changed (all rows).
	public void pageUp() throws SQLException {
		if( page != 0 ) {
			if( --page < 0 ) {
				page = 0;
			}
			loadPage(null);
		}
	}


	/**
	 * Page Up and Page Down scroll within a page, as in any table.  At the top or bottom
	 * of a page they go to the previous or next one.
	 */
	private void addPageKeys(final JTable jt, final JScrollPane jsp) {
		// while a page asked for by a key is being read: is it the next one?  Otherwise null
		final Boolean[] turning = new Boolean[1];

		// when it arrives, show its first row going down, or its last going up
		addTableModelListener(new TableModelListener() {
			@Override
			public void tableChanged(TableModelEvent e) {
				final Boolean down = turning[0];
				if( down == null ) {
					return;
				}
				turning[0] = null;
				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						Rectangle cell = jt.getCellRect(down ? 0 : jt.getRowCount()-1, 0, true);
						cell.x = jt.getVisibleRect().x;
						jt.scrollRectToVisible(cell);
					}
				});
			}
		});

		jt.addKeyListener(new KeyAdapter() {
			// keyTyped never says which key it was, so this has to be keyPressed
			@Override
			public void keyPressed(KeyEvent e) {
				boolean down = e.getKeyCode() == KeyEvent.VK_PAGE_DOWN;
				if( (!down && e.getKeyCode() != KeyEvent.VK_PAGE_UP) || e.getModifiersEx() != 0 ) {
					return;
				}
				if( jt.getRowCount() == 0 || (down ? page >= pages-1 : page <= 0)) {
					return;
				}
				// is the last row (going down) or the first (going up) already showing?
				// Without the spacing: the table doesn't scroll the last pixel into view
				Rectangle cell = jt.getCellRect(down ? jt.getRowCount()-1 : 0, 0, false);
				Rectangle view = jt.getVisibleRect();
				boolean atEdge = down ? view.y+view.height >= cell.y+cell.height : view.y <= cell.y;
				if( !atEdge ) {
					// the table scrolls
					return;
				}
				e.consume();
				if( turning[0] != null ) {
					// don't skip pages while one is still being read
					return;
				}
				turning[0] = down;
				try {
					if( down ) {
						pageDown();
					} else {
						pageUp();
					}
				} catch (SQLException er) {
					turning[0] = null;
					logError(er,jsp);
				}
			}
		});
	}

	// We provide our own version of a scroll pane that includes
	// the page up and page down buttons by default.
	public JScrollPane createPagingScrollPaneForTable(JTable jt, PagingListener listner) {
		table = jt;
		this.listner = listner;
		final JScrollPane jsp = new JScrollPane(jt);
		TableModel tmodel = jt.getModel();

		// Don't choke if this is called on a regular table . . .
		if (!(tmodel instanceof PagingModel)) {
			return jsp;
		}

		final PagingModel model = (PagingModel) tmodel;

		addPageKeys(jt, jsp);

		// Okay, go ahead and build the real scroll pane

		upButton = new JButton(new ArrowxIconx(ArrowxIconx.UP));
		//upButton.setForeground(Color.RED);
		//upButton.setBackground(Color.yellow);
		upButton.setEnabled(false); 
		downButton = new JButton(new ArrowxIconx(ArrowxIconx.DOWN));
		//downButton.setForeground(Color.RED);
		//downButton.setBackground(Color.yellow);
		downButton.setEnabled(false); 

		upButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				try {
					model.pageUp();
				} catch (SQLException e) {
					logError(e,jsp);
				}

				/*
				 * do this in loadpage so it will be done correctly when the loadpage is called from other places
				// If we hit the top of the data, disable the up button.
				if (model.getPageOffset() == 0) {
					upButton.setEnabled(false);
				} else {
					downButton.setEnabled(true);
				}

				 */
			}
		});

		downButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				try {
					model.pageDown();
				} catch (SQLException e) {
					logError(e,jsp);
				}

				/*
				 * do this in loadpage so it will be done correctly when the loadpage is called from other places
				 *
				// If we hit the bottom of the data, disable the down button.
				if (model.getPageOffset() == (model.getPageCount() - 1)) {
					downButton.setEnabled(false);
				} else {
					upButton.setEnabled(true);
				}
				 */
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

	protected static void logError(Throwable e, Component jsp) {
		JOptionPane.showMessageDialog(jsp,e.toString(),"Error",JOptionPane.ERROR_MESSAGE);

	}

	public int getPageOffset() {
		return page;
	}

	public void gotoPage(int pg) throws SQLException {
		if( pg != page && pg >=0 && pg <= pages-1) {
			page = pg;
			loadPage(null);
		}
	}

	public void setUpdateCount(int updateCount) {
		// start with both enabled
		downButton.setEnabled(false);
		upButton.setEnabled(false);
		// drop the previous result so its rows aren't shown under the update count
		synchronized (cursorLock) {
			closeResult();
			data = new ArrayList<>();
		}
		truncated = false;
		max = page= pages = 0;
		headers = new String[1];
		headers[0] = "Updated "+updateCount+(updateCount == 1?" record.":" records.");
		types = new Class<?>[headers.length];
		types[0] = String.class;
		if( listner != null ) {
			listner.endLoading(0,0,0,0);
		}

	}
}

//Record.java
//A simple data structure for use with the PagingModel demo.
//



//ArrowIcon.java
//A simple implementation of the Icon interface that can make
//Up and Down arrows.
//

class ArrowxIconx implements Icon {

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

	public ArrowxIconx(int which) {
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
