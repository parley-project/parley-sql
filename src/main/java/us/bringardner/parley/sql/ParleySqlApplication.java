package us.bringardner.parley.sql;

import java.awt.event.InputEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.GeneralPath;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringWriter;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.Format;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.AbstractAction;
import javax.swing.Action;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.ProgressMonitor;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.border.EmptyBorder;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.plaf.metal.MetalTabbedPaneUI;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultEditorKit;
import javax.swing.text.Document;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.fife.ui.autocomplete.AutoCompletion;
import org.fife.ui.autocomplete.BasicCompletion;
import org.fife.ui.autocomplete.DefaultCompletionProvider;
import org.fife.ui.autocomplete.ShorthandCompletion;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.Token;
import org.fife.ui.rsyntaxtextarea.TokenImpl;
import org.fife.ui.rsyntaxtextarea.folding.CurlyFoldParser;
import org.fife.ui.rsyntaxtextarea.folding.FoldParserManager;
import org.fife.ui.rtextarea.RTextScrollPane;

import us.bringardner.swing.find.FindPanel;
import us.bringardner.parley.simplechart.DefaultSampleLabelRenderer;
import us.bringardner.parley.simplechart.DefaultXLabelRenderer;
import us.bringardner.parley.simplechart.DefaultYLabelRenderer;
import us.bringardner.parley.simplechart.LabelRenderer;
import us.bringardner.parley.sql.JdbcParameterController.Parameter;
import us.bringardner.parley.sql.MacroController.SerchAndReplaceMacro;
import us.bringardner.parley.sql.PagingModel.PagingListener;
import us.bringardner.parley.sql.PlotDialog.ChartType;
import us.bringardner.parley.sql.config.Configuration;
import us.bringardner.parley.sql.config.JarFileProfile;
import us.bringardner.parley.sql.config.JarFileProfileDialog;
import us.bringardner.parley.sql.config.PasswordStore;
import us.bringardner.parley.sql.database.Column;
import us.bringardner.parley.sql.database.ColumnMutableTreeNode;
import us.bringardner.parley.sql.database.CreateTable;
import us.bringardner.parley.sql.database.DatabaseMutableTreeNode;
import us.bringardner.parley.sql.database.SchemaMutableTreeNode;
import us.bringardner.parley.sql.database.SqlNames;
import us.bringardner.parley.sql.database.Table;
import us.bringardner.parley.sql.database.TableMutableTreeNode;
import us.bringardner.parley.sql.library.LibraryPanel;

import us.bringardner.parley.files.FileSource;
import us.bringardner.parley.files.FileSourceFilter;
import us.bringardner.parley.files.swing.RecentFileMenu;
import us.bringardner.parley.brand.ParleyBrand;
import us.bringardner.parley.core.BuildInfo;
import us.bringardner.parley.core.NamedExecutors;
import us.bringardner.parley.core.NamedThreadFactory;
import us.bringardner.swing.progress.ProgressMonitorUpdater;
import java.util.function.BooleanSupplier;
import us.bringardner.swing.menu.StandardMenus;

public class ParleySqlApplication extends JFrame implements ClipboardOwner {

	private static final System.Logger LOG = System.getLogger(ParleySqlApplication.class.getName());
	static final String puntuation = "[\\$\\.\\#\\%\\&\\*\\:0-9]";

	static final String plot = ".*("
			// the series column is optional: "plot total ..." or "plot series, total ..."
			+ "plot\\s+(?:(?<name>\\w+)\\s*,\\s*)?"
			+ "(?<data>\\w+)"
			+ "\\s+as\\s+"
			+ "(?<type>\\w+)"
			+ "\\s+chart"
			+ "\\sby"
			+ "\\s+(?<yaxis>\\w+)"
			+"("
			+ "(\\s+[Yy][Ff]ormat\\s?=\\s?(?<yformat>(\\w|"+puntuation+")+))|"
			+ "(\\s+[Xx][fF]ormat\\s?=\\s?(?<xformat>(\\w|"+puntuation+")+))|"
			+ "(\\s+[Ss]ample[fF]ormat\\s?=\\s?(?<sampleformat>(\\w|"+puntuation+")+))"
			+ ")*"
			+ ").*"
			;

	public static final Pattern plotPattern = Pattern.compile(plot);

	public static class PlotContext {

		public String yaxis;
		public String name;
		public String data;
		public ChartType type;
		public LabelRenderer yformat;
		public LabelRenderer xformat;
		public LabelRenderer sampleFormat;

		public List<Throwable> errors = new ArrayList<Throwable>();
	}


	public static void setLookandFeel(String[] args) {

		final List<String> argList = Arrays.asList(args);
		// Explicitly turn on font antialiasing.
		try {
			System.setProperty("swing.aatext", "true");
		} catch (Throwable e) {
			// can't do anything about this
		}

		// Use screen menu bar, if not switched off explicitly
		try {
			if (System.getProperty("apple.laf.useScreenMenuBar") == null && System.getProperty("com.apple.macos.useScreenMenuBar") == null) {
				System.setProperty("xapple.laf.useScreenMenuBar", "true");
				System.setProperty("xcom.apple.macos.useScreenMenuBar", "true");
			}
		} catch (Throwable e) {
			// can't do anything about this
		}

		// Add Quaqua to the lafs
		ArrayList<LookAndFeelInfo> infos = new ArrayList<LookAndFeelInfo>(Arrays.asList(UIManager.getInstalledLookAndFeels()));
		//infos.add(new LookAndFeelInfo("Quaqua", QuaquaManager.getLookAndFeelClassName()));
		UIManager.setInstalledLookAndFeels(infos.toArray(new LookAndFeelInfo[infos.size()]));

		int index = argList.indexOf("-include");
		if (index != -1 && index < argList.size() - 1) {
			HashSet<String> includes = new HashSet<>();
			includes.addAll(Arrays.asList(((String) argList.get(index + 1)).split(",")));
			//QuaquaManager.setIncludedUIs(includes);
		}

		index = argList.indexOf("-exclude");
		if (index != -1 && index < argList.size() - 1) {
			HashSet<String> excludes = new HashSet<>();
			excludes.addAll(Arrays.asList(((String) argList.get(index + 1)).split(",")));

			//QuaquaManager.setExcludedUIs(excludes);
		}

		index = argList.indexOf("-laf");
		String lafName;
		if (index != -1 && index < argList.size() - 1) {
			lafName = (String) argList.get(index + 1);
		} else {
			//lafName = QuaquaManager.getLookAndFeelClassName();
			lafName = "default";
		}

		if (!lafName.equals("default")) {

			if (lafName.equals("system")) {
				lafName = UIManager.getSystemLookAndFeelClassName();
			} else if (lafName.equals("crossplatform")) {
				lafName = UIManager.getCrossPlatformLookAndFeelClassName();
			}

			try {
				//LookAndFeel laf = (LookAndFeel) Class.forName(lafName).newInstance();
				UIManager.setLookAndFeel(lafName);
			} catch (Exception e) {
				LOG.log(System.Logger.Level.WARNING, "Error setting " + lafName + " in UIManager.");
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
		}

	}

	private List<LibraryPanel> libraries = new ArrayList<>();
	private KeepaliveProcess keepalive = new KeepaliveProcess();


	public long lastExecuteStart;


	public long lastExecuteStop;


	private static  List<ParleySqlApplication> procs = new ArrayList<>();
	private synchronized static void register(ParleySqlApplication p) {
		procs.add(p);
	}

	private synchronized static void close(ParleySqlApplication p) {
		if( !p.saveOrDiscard()) {
			return;
		}

		if( procs.size() == 1) {
			Object[] options = {"Close and Exit","Cancel"};
			int n = JOptionPane.showOptionDialog(p,
					"Closing this window will cause the application to exit.",
					"Warning",
					JOptionPane.YES_NO_OPTION,
					JOptionPane.DEFAULT_OPTION,
					null,
					options,
					options[1]);
			// Cancel, or the dialog was closed
			if( n != 0 ) {
				return;
			}
		}

		procs.remove(p);
		p.keepalive.stop();
		if( p.tmodel instanceof PagingModel ) {
			// not here: it waits if an export is still reading the result
			Background.run(((PagingModel)p.tmodel)::close);
		}
		p.dispose();

		if( procs.size() == 0 ) {
			System.exit(0);
		}

	}

	/** Offers to save what isn't saved in this window.  False to leave things as they are. */
	private boolean saveOrDiscard() {
		if( hasUnsavedEdits() && !askToSave("There are unsaved changes to your SQL, parameters or Replace entries",
				this::actionSave, this::hasChanged)) {
			return false;
		}
		for(LibraryPanel l : libraries) {
			if( l.hasChanged() && !askToSave(l.unsavedMessage(), l::actionSave, l::hasChanged)) {
				return false;
			}
		}
		return true;
	}

	private boolean askToSave(String message, Runnable save, BooleanSupplier stillChanged) {
		Object[] options = {"Close anyway","Save then close","Cancel"};
		int n = JOptionPane.showOptionDialog(this, message, "Warning",
				JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.DEFAULT_OPTION, null, options, options[1]);
		if( n == 1 ) {
			save.run();
			// still unsaved: the save failed, or choosing a file was cancelled
			return !stillChanged.getAsBoolean();
		}
		return n == 0;
	}

	private void showAbout() {
		JOptionPane.showMessageDialog(this, aboutText(), "About Parley SQL", JOptionPane.INFORMATION_MESSAGE,
				new ImageIcon(ParleyBrand.icon(128)));
	}

	/** Exit, or Command-Q: every window gets the chance to save first. */
	private static boolean okToQuit() {
		List<ParleySqlApplication> windows;
		synchronized (ParleySqlApplication.class) {
			windows = new ArrayList<>(procs);
		}
		for(ParleySqlApplication window : windows) {
			if( !window.saveOrDiscard()) {
				return false;
			}
		}
		return true;
	}

	private static boolean controlPressed;

	private static class KeyChecker implements KeyEventDispatcher {
		@Override
		public boolean dispatchKeyEvent(KeyEvent ke) {
			synchronized (KeyChecker.class) {
				switch (ke.getID()) {
				case KeyEvent.KEY_PRESSED:
					if (ke.getKeyCode() == KeyEvent.VK_CONTROL) {
						controlPressed = true;
					}
					break;

				case KeyEvent.KEY_RELEASED:
					if (ke.getKeyCode() == KeyEvent.VK_CONTROL) {
						controlPressed = false;
					}
					break;
				}
				return false;
			}
		}
	}

	static {
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(new KeyChecker());
		defaultSqlDir = System.getProperty("user.home")+"/SQL";		
	}

	private class KeepaliveProcess implements Runnable {
		long lastDebug = 0;
		// written by the window-close thread and read by the keepalive thread; start true so stop() before run() sticks
		volatile boolean running = true;

		@Override
		public void run() {

			while(running) {
				try {
					JarFileProfile connection = getConnection();
					int timeInMili = connection.getKeepAliveTimeInSeconds()*1000;
					String sql = connection.getKeepAliveSQL();
					if( System.currentTimeMillis()-lastDebug > 30000) {
						//System.out.println("In Keep alive sql="+sql+" freq="+timeInMili+" "+(new Date()));
						lastDebug = System.currentTimeMillis();
					}

					if( sql != null && !sql.isBlank()) {
						if( timeInMili > 0 ) {
							synchronized (executeLock) {
								if( System.currentTimeMillis()-lastExecuteStop >= timeInMili ) {
									lastExecuteStart = System.currentTimeMillis();

									if( connection.isClosed()) {
										connection.connect();
									}
									Statement stmt = connection.createStatement();
									try {
										//long start = System.currentTimeMillis();
										stmt.executeQuery(sql);
										//System.out.println("keep alive ex time = "+(System.currentTimeMillis()-start)+" "+(new Date()));
									} finally {
										try {
											stmt.close();
										} catch (Exception e) {
										}
									}
									lastExecuteStop = System.currentTimeMillis();
								}
							}		
						}

					}
				} catch (Throwable e) {
				}
				// only sleep for 1 second so if keep alive time changes we won't be sleeping
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
				}
			}

			//System.out.println("Exiting keep alive "+(new Date()));

		}

		public void stop() {
			running = false;
		}
	}

	class Executor {
		// written last by the worker: readers that see done==true also see myrows/myheaders/mytypes/error
		volatile boolean done=false;
		ArrayList<Object[]> myrows;
		// for a chart, when the result can't be read a second time
		ChartData chartData;
		// the most rows that were read, when there may have been more; 0 otherwise
		int limitedTo;
		// read by shouldExecute() on the event thread while the query is still running
		volatile Statement stmt;
		// set by the event thread when the user cancels this execution
		volatile boolean cancelled;
		String[] myheaders;
		Class<?> [] mytypes;
		Throwable error;
		//List<Integer> widths = new ArrayList<>();

		void execute(String sql){
			synchronized (executeLock) {


				lastExecuteStart = System.currentTimeMillis();
				myrows = new ArrayList<Object[]>();
				ResultSet rs = null;
				
				try {
					int updateCount = -2;
					if( sql == null ) {
						return;
					}

					sql = sql.trim();
					if( sql.length()==0) {
						return;
					}
					PlotContext plot = new PlotContext();
					sql = lookForPlot(sql,plot);
					stmt = createStatement(sql);
					if( cancelled ) {
						closeQuietly(stmt);
						return;
					}
					boolean result = false;
					if (stmt instanceof PreparedStatement) {
						result = ((PreparedStatement) stmt).execute();
					} else {
						result = stmt.execute(sql);
					}
					if( cancelled ) {
						// the driver finished anyway; leave the table as it is
						closeQuietly(stmt);
						return;
					}

					if( !result ) {
						myheaders = new String[1];
						updateCount = stmt.getUpdateCount();
						myheaders[0]="Update count="+updateCount;
						mytypes = new Class<?> [1];
						mytypes[0] = String.class;

					} else {
						rs = stmt.getResultSet();
						myheaders = new String[] {"Null result set"};
					}

					int tot = 0;

					if( rs != null ) {
						ResultSetMetaData rmd = rs.getMetaData();
						int colWidths [] = prefsHistory.getColWidths(sql);
						int colCount=rmd.getColumnCount();
						if( colWidths == null || colWidths.length !=colCount+1) {							
							colWidths = new int[colCount+1];
						}
					
						if (tmodel instanceof PagingModel) {
							((PagingModel)tmodel).setResultSet(rs,colWidths);

						} else if(rs.next()) {
							
							myheaders = new String[rmd.getColumnCount()+1];
							myheaders[0]="idx";
							mytypes = new Class<?> [myheaders.length];
							mytypes[0] = Integer.class;
							
							for(int idx=1; idx <= colCount; idx++ ) {

								myheaders[idx] = rmd.getColumnLabel(idx);
								colWidths[idx]=(myheaders[idx].length());
								try {
									mytypes[idx] = BinaryValue.columnClass(Class.forName(rmd.getColumnClassName(idx)));
								} catch(Throwable e) {
									mytypes[idx] = Object.class;
								}
							}

							chartData = ChartData.columnsOf(rmd);
							// not every driver heeds setMaxRows
							int limit = Configuration.getInstance().getMaxRows();
							do {
								Object [] cols = new Object[myheaders.length];

								for(int idx=1; idx <= colCount; idx++ ) {
									cols[idx] = BinaryValue.of(rs.getObject(idx));
									tot++;
									if( mytypes[idx] == String.class) {
										if( cols[idx] != null ) {
											int w = colWidths[idx];
											if( w > 0 ) {
												w = (w+((String)cols[idx]).length())/2;
											} else {
												w = ((String)cols[idx]).length();
											}
											colWidths[idx]= w;
										}
									}
								}
								myrows.add(cols);
								chartData.add(cols);
								cols[0]= (myrows.size());
								if( myrows.size() == limit ) {
									limitedTo = limit;
									break;
								}
							} while(rs.next());

						} 
						if( tot == 0 ) {
							myheaders = new String[] {"No data returned"};
						} 
						if( plot.data != null) {
							showPlot(tmodel instanceof PagingModel ? currentChartData() : chartData, plot);
						}

					} else {
						// no result set
						if (tmodel instanceof PagingModel) {
							((PagingModel)tmodel).setUpdateCount(updateCount);
						}
					}

				} catch (Throwable e2) {
					error = e2;
				} finally {
					// the paging model keeps its result open, and closes it with its statement
					if (rs == null || !(tmodel instanceof PagingModel)
							|| ((PagingModel)tmodel).getResultSet() != rs) {
						try {
							rs.close();
						} catch (Exception e) {
						}
						try {
							stmt.close();
						} catch (Exception e) {
						}
					}
				}


				lastExecuteStop = System.currentTimeMillis();
				done = true;
			}
		}

		private void closeQuietly(Statement statement) {
			try {
				statement.close();
			} catch (Exception e) {
			}
		}

		/** Ask the driver to stop the statement.  Only if it can't is the connection closed. */
		void cancel() {
			cancelled = true;
			final Statement running = stmt;
			Background.run(new Runnable() {
				@Override
				public void run() {
					try {
						running.cancel();
					} catch (Exception e) {
						con.cancel();
					}
				}
			});
		}

		/** Bound the rows the driver has to buffer for the paging table. */
		private void applyRowLimit(Statement stmt) {
			int limit = Configuration.getInstance().getMaxRows();
			if( tmodel instanceof PagingModel ) {
				((PagingModel)tmodel).setRowLimit(limit);
			}
			if( limit > 0 ) {
				try {
					stmt.setMaxRows(limit);
				} catch (Exception e) {
					// driver doesn't support it; fall back to unlimited
				}
			}
		}

		private Statement createStatement(String sql) throws SQLException {
			Statement ret = createStatement0(sql);
			applyRowLimit(ret);
			return ret;
		}

		private Statement createStatement0(String sql) throws SQLException {
			Statement ret = null;
			String url = con.getUrl();
			boolean mySql = url != null && (url.startsWith("jdbc:mysql:") || url.startsWith("jdbc:mariadb:"));
			boolean postgres = url != null && url.startsWith("jdbc:postgresql:");
			int placeholders = SqlPlaceholders.count(sql, mySql, postgres);
			// only a prepared statement turns ?? back into ?
			if( placeholders == 0 && !(postgres && sql.contains("??"))) {
				if (scrollable && tmodel instanceof PagingModel) {
					ret = getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE);
				} else {
					ret = getConnection().createStatement();
				}
			} else {
				Parameter[] params = jdbcParameterPanel.getJdbcParameterController().getParameters();
				String problem = JdbcParameterController.problem(params, placeholders);
				if( problem != null ) {
					// better not to run it than to run it with some other value
					throw new SQLException(problem);
				}

				PreparedStatement pstmt = null;
				if (scrollable && tmodel instanceof PagingModel) {
					try {
						pstmt = getConnection().prepareStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,sql);
					} catch(Throwable e) {
						LOG.log(System.Logger.Level.WARNING, e.toString(), e);
						throw e;
					}
				} else {
					pstmt = getConnection().prepareStatement(sql);
				}

				try {
					for(int par=0; par < params.length && par < placeholders; par++ ) {
						Parameter p = params[par];
						pstmt.setObject(par+1, p.getValue());
					}
				} catch (SQLException e) {
					closeQuietly(pstmt);
					throw e;
				}
				ret = pstmt;
			}

			return ret;
		}

	}


	private  class CustomAdapter extends MouseAdapter
	{
		private JTabbedPane tabbedPane1;

		public CustomAdapter ( JTabbedPane tabbedPane )
		{
			super ();
			this.tabbedPane1 = tabbedPane;
		}

		public void mousePressed ( MouseEvent e )
		{
			final int index = tabbedPane1.getUI ().tabForCoordinate ( tabbedPane1, e.getX (), e.getY () );
			if ( index >= 0 ) {
				if ( SwingUtilities.isLeftMouseButton ( e ) ) {
					if ( tabbedPane1.getSelectedIndex () != index ) {
						tabbedPane1.setSelectedIndex ( index );
						if( index == 0 ) {
							docreateAutoCompleteInBackgroung();
						}
					} else if ( tabbedPane1.isRequestFocusEnabled () ) {
						tabbedPane1.requestFocusInWindow ();
					}
					return;
				}

				if( index > 0 ) {
					if ( e.isPopupTrigger() || SwingUtilities.isRightMouseButton ( e ) )
					{
						final JPopupMenu popupMenu = new JPopupMenu ();

						final JMenuItem close = new JMenuItem ( "Close" );
						close.addActionListener ( new ActionListener () {
							public void actionPerformed ( ActionEvent e ) {
								LibraryPanel library = libraries.get(index-1);
								if( library.hasChanged()
										&& !askToSave(library.unsavedMessage(), library::actionSave, library::hasChanged)) {
									return;
								}
								tabbedPane1.removeTabAt ( index );
								//  [0] == SQL
								libraries.remove(index-1);
								saveLibraryPrefs();
								docreateAutoCompleteInBackgroung();
							}
						} );

						popupMenu.add ( close );

						/*
						final JMenuItem closeAll = new JMenuItem ( "Close all libraries" );
						closeAll.addActionListener ( new ActionListener ()
						{
							public void actionPerformed ( ActionEvent e )
							{
								tabbedPane1.removeAll ();
								libraries = new ArrayList<>();
								saveLibraryPrefs();
							}
						} );
						popupMenu.add ( closeAll );
						 */

						final JMenuItem revert = new JMenuItem ( "Revert" );
						revert.addActionListener ( new ActionListener ()
						{
							public void actionPerformed ( ActionEvent e )
							{
								if( index <= libraries.size()) {
									try {
										libraries.get(index-1).revert();
										createAutoComplete();
									} catch (IOException e1) {
										logError(e1, "Can't open library");
									}
								}
							}
						} );
						popupMenu.add ( revert );

						final Rectangle tabBounds = tabbedPane1.getBoundsAt ( index );
						popupMenu.show ( tabbedPane1, tabBounds.x, tabBounds.y + tabBounds.height );
					}
				}
			}
		}
	}
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final String PARAMETER_INDICATOR = "-- PaReMeTeRs --";
	private static final String MACRO_INDICATOR = "-- Macros  --";
	private static final String PREF_LAST_DIR = "LAST_DIR";
	private static final String PREF_AUTO_COMPLETE = "AUTO_COMPLETE";
	public static final String PREF_HISTORY = "HistoryList";
	private static final String PREF_LIBRARY = "Library";



	public static String readFile(FileSource file) throws IOException {
		StringBuilder ret = new StringBuilder();
		Scanner in = new Scanner(file.getInputStream());
		try {
			while(in.hasNextLine()) {
				ret.append(in.nextLine()+"\n");
			}

		}finally{
			try {
				in.close();
			} catch (Exception e) {
			}
		}
		return ret.toString();
	}




	/** Asks which columns to draw, and draws a chart of the current query result. */
	protected void actionChart() {
		if( execButton.getText().equals("Cancel")) {
			chartMessage("Wait for the query to finish.");
			return;
		}
		try {
			ChartData data = currentChartData();
			if( data == null || data.getRows().isEmpty()) {
				chartMessage("Run a query first.");
				return;
			}
			SelectPlotFromRsDialog d = new SelectPlotFromRsDialog();
			d.setLocationRelativeTo(this);
			PlotContext ctx = d.showDialog(data);
			if( ctx != null ) {
				showPlot(data, ctx);
			}
		} catch (SQLException e) {
			logError(e, "Can't draw the chart");
		}
	}

	/** The result on screen, or null if there is none. */
	private ChartData currentChartData() throws SQLException {
		if( !(tmodel instanceof PagingModel)) {
			// collected as the rows were read, which some drivers allow only once
			return shownData;
		}
		PagingModel paging = (PagingModel)tmodel;
		synchronized (paging.getCursorLock()) {
			ResultSet rs = paging.getResultSet();
			// the whole result, not only the page on screen
			return rs == null || rs.isClosed() || paging.getRowCount() == 0 ? null : ChartData.read(rs);
		}
	}

	private void chartMessage(String message) {
		JOptionPane.showMessageDialog(this, message, "Chart", JOptionPane.INFORMATION_MESSAGE);
	}

	void showPlot(ChartData data, PlotContext ctx) throws SQLException {
		if( data != null && ctx != null && ctx.data!=null&&ctx.yaxis!=null && ctx.type!=null) {
			Integer s1=null;
			Integer s2=null;
			Integer s3=null;
			List<String> columns = new ArrayList<>();
			for(int idx=1,sz=data.getColumnCount(); idx <= sz; idx++ ) {
				String name = data.getLabel(idx);
				columns.add(name);
				if( name.equals(ctx.name)) {
					s1 = idx;
				} 
				if( ctx.data.equals(name)) {
					s2 = idx;
				} 
				if( ctx.yaxis.equals(name)) {
					s3 = idx;
				}
			}
			List<String> missing = new ArrayList<>();
			if( ctx.name != null && s1 == null ) {
				missing.add(ctx.name);
			}
			if( s2 == null ) {
				missing.add(ctx.data);
			}
			if( s3 == null ) {
				missing.add(ctx.yaxis);
			}
			if( !missing.isEmpty()) {
				JOptionPane.showMessageDialog(this, "The query has no column named "+String.join(" or ", missing)
						+".\nIts columns are: "+String.join(", ", columns), "Cannot draw the chart", JOptionPane.ERROR_MESSAGE);
				return;
			}
			if( ctx.errors.size() > 0 ) {
				StringBuilder mes = new StringBuilder();
				for(Throwable e : ctx.errors) {
					mes.append(e.getLocalizedMessage()+"\n");
				}
				JOptionPane.showMessageDialog(this, mes, "There are some errors in your plot statement.", JOptionPane.ERROR_MESSAGE);
				return;
			}
			PlotDialog pd = new PlotDialog();
			pd.setLocationRelativeTo(ParleySqlApplication.this);
			pd.showDialog(data, ctx);
		}
	}

	/** True if there is nothing here but comments and blank space. */
	static boolean hasNoSql(String sql) {
		return sql.replaceAll("(?s)/\\*.*?\\*/|--[^\n]*", "").isBlank();
	}

	public String lookForPlot(String sql,PlotContext ctx) throws SQLException {
		/*
plot  deviceName,amount
as line_chart by dt
		 */

		PlotStatement found = PlotStatement.find(sql);
		Matcher matcher = found.matcher;

		if (matcher != null) {
			ctx.name = matcher.group("name");
			ctx.data = matcher.group("data");
			ctx.yaxis = matcher.group("yaxis");


			String type = matcher.group("type").toLowerCase();
			if("line".equals(type)) {
				ctx.type = ChartType.Line;
			} else if("bar".equals(type)) {
				ctx.type = ChartType.Bar;
			} else if("pie".equals(type)) {
				ctx.type = ChartType.Pie;			
			} else {
				logError(new RuntimeException("Invalide chart type="+type), "");
				return sql;
			}

			ctx.yformat = getFormatter(ctx,"yformat",matcher);
			ctx.xformat = getFormatter(ctx,"xformat",matcher);
			ctx.sampleFormat = getFormatter(ctx,"sampleformat",matcher);
		} 

		return found.sql;

	}

	@SuppressWarnings("unused")
	static LabelRenderer getFormatter(PlotContext ctx,String name, Matcher matcher) {
		LabelRenderer ret = null;

		String fmt = matcher.group(name);
		if( fmt != null && !fmt.isBlank()) {
			FType type = null;
			try {
				type = FType.valueOf(fmt.toLowerCase());	
			} catch (Exception e) {
			}


			Format f = null;

			if( type != null ) {
				switch(type) {
				case currency:f = NumberFormat.getCurrencyInstance(); 
					break;
				case percent:f = NumberFormat.getPercentInstance();
					break;

				case date:f = DateFormat.getDateInstance(); 
					break;
				case datetime:f = DateFormat.getDateTimeInstance(); 
					break;
				case time:
					f = DateFormat.getTimeInstance(); 
					break;

				default:
					ctx.errors.add(new RuntimeException("format type must be one of "+FType.values()+" not "+type));
					f = NumberFormat.getNumberInstance();
					break;
				}
			} else {
				try {
					String tmp = String.format(fmt, 1234.5678);
				} catch (Exception e) {
					ctx.errors.add(e);
					return null;
				}
			}

			try {
				final Format formatObject = f;
				if(name.equals("yformat")) {
					ret = new DefaultYLabelRenderer() {
						@Override
						public String format(double value) {
							if( formatObject !=null) {
								return formatObject.format(value);
							}
							return String.format(fmt,value);
						}	
					};
				} else if(name.equals("xformat")) {
					ret = new DefaultXLabelRenderer() {
						@Override
						public String format(double value) {
							if( formatObject !=null) {
								String str = formatObject.format(value);
								return str;
							}
							return String.format(fmt,value);
						}	
					};
				} else if(name.equals("sampleformat")) {
					ret = new DefaultSampleLabelRenderer() {
						@Override
						public String format(double value) {
							if( formatObject !=null) {
								return formatObject.format(value);
							}
							return String.format(fmt,value);
						}	
					};
				} else {
					throw new RuntimeException("format must be one of xformat,yformat or sampleformat) not "+name);
				}
			} catch (Throwable e) {
				ctx.errors.add(e);
			}
		}

		return ret;
	}


	private JPanel contentPane;
	private RSyntaxTextArea sqlEditorPane;
	private FileSource file;
	// the file being edited had Windows line endings
	private boolean windowsLineEndings;
	private FileSource dir;





	static boolean isMac = false;

	private static final String ARTIFACT = "parley-sql";

	/** The version, commit and build time, from the jar. */
	static String aboutText() {
		BuildInfo build = BuildInfo.of(ARTIFACT);
		return "Parley SQL " + build.getVersion() + "\n" + build.getDetail();
	}

	/**
	 * Launch the application.
	 * @throws InterruptedException 
	 */
	public static void main(String[] args) throws Exception {

		if (Arrays.asList(args).contains("--version")) {
			System.out.println(BuildInfo.versionReport(ARTIFACT));
			return;
		}
		// before any window exists
		StandardMenus.useScreenMenuBar("Parley SQL");
		Look.install();


		isMac = System.getProperty("os.name", "").toLowerCase().startsWith("mac");

		if (isMac) {
			//setLookandFeel(args);
			//UIManager.setLookAndFeel(QuaquaManager.getLookAndFeel());

			// Ensure OSX key bindings are used for copy, paste etc
			// Use the Nimbus keys and ensure this occurs before any component creation
			addOSXKeyStrokes1((InputMap) UIManager.get("EditorPane.focusInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("FormattedTextField.focusInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("PasswordField.focusInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("TextField.focusInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("TextPane.focusInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("TextArea.focusInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("Table.ancestorInputMap"));
			addOSXKeyStrokes1((InputMap) UIManager.get("Tree.focusInputMap"));
		}



		PasswordStore.migrate(Configuration.getInstance());

		JarFileProfileDialog dialog = new JarFileProfileDialog();
		dialog.setLocationRelativeTo(null);
		JarFileProfile config = JarFileProfileDialog.getAutoStart();
		if( config == null ) {
			LOG.log(System.Logger.Level.DEBUG, "No auto start so start dialog");
			config = dialog.showDialog();
			LOG.log(System.Logger.Level.DEBUG, "After No auto start so start dialog");
		} 
		LOG.log(System.Logger.Level.DEBUG, "Should have config "+config);
		if( config != null)  {

			try {
				LOG.log(System.Logger.Level.DEBUG, "Connecting");
				config.connect();
			} catch (Exception e) {
				LOG.log(System.Logger.Level.WARNING, "Can't connect "+e);
				JOptionPane.showMessageDialog(null, e.getMessage(), "Can't connect", JOptionPane.ERROR_MESSAGE);
				config = dialog.showDialog(config);
				LOG.log(System.Logger.Level.DEBUG, "Should have config 02 "+config);
				try {
					LOG.log(System.Logger.Level.DEBUG, "Connecting 02");
					config.connect();
				} catch (Exception e2) {
					LOG.log(System.Logger.Level.WARNING, "Can't connect 02 "+e2);
					JOptionPane.showMessageDialog(null, e2.getMessage(), "Can't connect", JOptionPane.ERROR_MESSAGE);
					config = null;
				}			
			}
		}

		if( config == null ) {
			System.exit(0);
		} 





		actionOpenWindow(config);



	}


	private static void actionOpenWindow(final JarFileProfile config) {
		// tells the splash screen to go away: the window is up, or it never will be
		final AtomicBoolean done = new AtomicBoolean();

		new NamedThreadFactory("parley-sql-splash").daemon(false).newThread(new Runnable() {

			@Override
			public void run() {
				BufferedImage hero = ParleyBrand.hero();
				int height = 600;
				int width = height*hero.getWidth()/hero.getHeight();
				final JLabel label = new JLabel(new ImageIcon(hero.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH)));

				final JFrame f = new JFrame("Parley SQL");
				f.setUndecorated(true);
				f.getContentPane().add(label);
				f.pack();
				f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				f.setLocationRelativeTo(null);
				SwingUtilities.invokeLater(new Runnable() {

					@Override
					public void run() {
						f.setVisible(true);						
					}
				});


				while(!done.get()) {
					try {
						Thread.sleep(90);
					}
					catch(InterruptedException e) {
					}
				}
				try {
					SwingUtilities.invokeLater(new Runnable() {

						@Override
						public void run() {
							f.dispose();
						}
					});
				} catch(Throwable e) {}
			}
		}).start();

		new NamedThreadFactory("parley-sql-window").daemon(false).newThread(new Runnable() {
			@Override
			public void run() {

				try {
					final ParleySqlApplication frame = new ParleySqlApplication(config);
					frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
					frame.setLocationRelativeTo(null);
					frame.addWindowListener(new WindowAdapter() {
						@Override
						public void windowClosing(WindowEvent e) {
							close(frame);
						}	
					});
					register(frame);
					EventQueue.invokeLater(new Runnable() {
						public void run() {
							try {
								frame.setVisible(true);
							} catch (Exception e) {
								LOG.log(System.Logger.Level.WARNING, e.toString(), e);
								windowFailed(e, done);
								return;
							}
							done.set(true);
						}
					});

				} catch (Throwable e1) {
					LOG.log(System.Logger.Level.WARNING, e1.toString(), e1);
					EventQueue.invokeLater(new Runnable() {
						public void run() {
							windowFailed(e1, done);
						}
					});
				}


			}
		}).start();


	}

	/** Takes down the splash screen and says why there is no window.  Exits if there are no others. */
	private static void windowFailed(Throwable error, AtomicBoolean done) {
		done.set(true);
		JOptionPane.showMessageDialog(null, error.toString(), "Can't open the window", JOptionPane.ERROR_MESSAGE);
		if( procs.isEmpty()) {
			System.exit(1);
		}
	}



	private JarFileProfile con = null;
	private ArrayList<Object[]> rows = new ArrayList<>();
	private String[] tableModelHeaders;
	private Class<?>[] types;
	private static Preferences prefsx = Preferences.userNodeForPackage(ParleySqlApplication.class);
	private Configuration config;
	private History prefsHistory;
	private Preferences prefsLibrary;
	private List<String> autoCompleteTables = new ArrayList<>();
	private PageGoToDialog gotoDialog = new PageGoToDialog();

	AbstractTableModel tmodel = new PagingModel();
	AbstractTableModel tmodel1 = new AbstractTableModel () {

		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;


		@Override
		public String getColumnName(int column) {
			String ret = "";
			if( tableModelHeaders != null && tableModelHeaders.length > column) {
				ret = tableModelHeaders[column];
			}
			//System.out.println("get header col="+column+" ret = "+ret);

			return ret;
		}


		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			//System.out.println("here");
			if( rowIndex<0 || rowIndex>=rows.size()) {
				return null;
			}
			Object[] row = rows.get(rowIndex);
			if( columnIndex >= row.length) {
				return null;
			}

			Object ret =  rows.get(rowIndex)[columnIndex];
			/*
			if( ret != null ) {
				System.out.println("col="+columnIndex+" type="+ret.getClass().getName());
			}
			 */
			return ret;
		}

		@Override
		public int getRowCount() {
			//System.out.println("get row size="+rows.size());
			return rows.size();
		}

		@Override
		public java.lang.Class<?> getColumnClass(int col) {
			Class<?> ret = String.class;
			if(types != null && types.length > col && types[col] != null) {
				ret = types[col];
			}

			return ret;
		};

		@Override
		public int getColumnCount() {
			int ret = 0;
			if( tableModelHeaders != null ) {
				ret = tableModelHeaders.length;
			}
			return ret;
		}
	};
	private JTable table;
	// replaced/cleared on the event thread and read by the worker and monitor
	private volatile Executor exe;
	private Object executeLock = new Object(); 
	//private DefaultCompletionProvider provider;
	private String originalText = "";
	/** The parameters and Replace entries as last loaded or saved. */
	private String originalSettings = "";
	private JdbcParameterPanel jdbcParameterPanel;
	private JButton execButton;
	/** The rows on screen for a chart, when the result can't be read a second time. */
	private ChartData shownData;
	private JLabel colHeader;
	private AutoCompletion autoComplete;
	private JTree databaseTree;
	private TreeLoader treeLoader;
	/** How the database wants names written; read with the tree, as asking can be slow. */
	private volatile SqlNames sqlNames;
	private JTextField pageSizeField;
	private JLabel messageLabel;
	private JButton btnPageUp;
	private JButton btnPageDown;
	private JButton btnPageToStart;
	private JButton btnPageToEnd;
	private FileSource lastExported;
	private JButton gotoButton;
	private JButton historyButton;
	private boolean scrollable;
	private JTabbedPane tabbedPane;
	private JMenu openRecentMenu;
	/** The same menu as openRecentMenu, or null if its list can't be read. */
	private RecentFileMenu recentMenu;
	private FileSource libDir;
	private JMenuItem mntmRevertFile;

	private FindPanel findPanel;

	private static String defaultSqlDir;



	public JarFileProfile getConnection() throws SQLException {
		if( con.isClosed()) {
			con.connect();
		}
		return con;
	}

	private static void addOSXKeyStrokes1(InputMap inputMap) {
		int MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, MASK), DefaultEditorKit.copyAction);
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_X, MASK), DefaultEditorKit.cutAction);
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_V, MASK), DefaultEditorKit.pasteAction);
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, MASK), DefaultEditorKit.selectAllAction);
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, KeyEvent.SHIFT_DOWN_MASK |MASK), DefaultEditorKit.selectionBeginLineAction);
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, KeyEvent.SHIFT_DOWN_MASK| MASK), DefaultEditorKit.selectionEndLineAction);

	}


	private void createRecentMenu() {
		try {
			recentMenu = RecentMenu.create(java.util.prefs.Preferences.userRoot().node("com/jdbctool/recent"),
					prefsx, config.getMaxRecent());
			recentMenu.addActionListener(e -> {
				if( e.getSource() instanceof FileSource ) {
					if( hasUnsavedEdits() && JOptionPane.showConfirmDialog(this," There are unsaved changes.\nDo you want to discard them?") != JOptionPane.OK_OPTION) {
						return;
					}
					file = (FileSource) e.getSource();
					setTitle(file.getName());
					actionRevert();
				}
			});
			openRecentMenu = recentMenu;
		} catch (IOException e) {
			LOG.log(System.Logger.Level.WARNING, "Can't read the recent files: "+e);
			openRecentMenu = new JMenu("Open Recent");
			openRecentMenu.setEnabled(false);
		}
	}
	public ParleySqlApplication(JarFileProfile c) throws SQLException {
		if( c == null ) {
			//JOptionPane.showMessageDialog(this, "Null connection ????", "", JOptionPane.ERROR_MESSAGE);
			throw new SQLException("Null connection ????");
		}
		con = c;	
		scrollable = con.isScrollable();
		if( !scrollable) {
			tmodel = tmodel1;
		}


		preInit();

		tableModelHeaders = new String[]{};

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1145, 700);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		JSplitPane splitPane = new JSplitPane();
		splitPane.setOneTouchExpandable(true);
		contentPane.add(splitPane, BorderLayout.CENTER);

		JSplitPane splitPane_1 = new JSplitPane();
		splitPane_1.setResizeWeight(0.9);
		splitPane_1.setOrientation(JSplitPane.VERTICAL_SPLIT);
		splitPane_1.setOneTouchExpandable(true);

		splitPane.setRightComponent(splitPane_1);

		CurlyFoldParser curly = new CurlyFoldParser(){
			@Override
			public boolean isLeftCurly(Token t) {
				return t.getType()== TokenImpl.SEPARATOR && t.isSingleChar('(');
			}
			@Override
			public boolean isRightCurly(Token t) {
				return t.getType()== TokenImpl.SEPARATOR && t.isSingleChar(')');
			}
		};

		FoldParserManager.get().addFoldParserMapping(RSyntaxTextArea.SYNTAX_STYLE_SQL,curly);

		sqlEditorPane = new RSyntaxTextArea();
		sqlEditorPane.setSyntaxEditingStyle(RSyntaxTextArea.SYNTAX_STYLE_SQL);
		sqlEditorPane.setCodeFoldingEnabled(true);

		if (isMac ) {
			addOSXKeyStrokes1(sqlEditorPane.getInputMap());
		}

		sqlEditorPane.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "run-sql");
		sqlEditorPane.getActionMap().put("run-sql", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				runAtCursor();
			}
		});


		sqlEditorPane.getActionMap().put("cut", new Action() {

			@Override
			public void actionPerformed(ActionEvent e) {
				execute();
			}

			@Override
			public void setEnabled(boolean b) {
			}

			@Override
			public void removePropertyChangeListener(PropertyChangeListener listener) {
			}

			@Override
			public void putValue(String key, Object value) {
			}

			@Override
			public boolean isEnabled() {
				return true;
			}

			@Override
			public Object getValue(String key) {
				if( key.equals("name")) {
					return "cut";
				}

				return null;
			}

			@Override
			public void addPropertyChangeListener(PropertyChangeListener listener) {

			}
		});


		sqlEditorPane.addCaretListener(new CaretListener() {

			@Override
			public void caretUpdate(CaretEvent e) {
				try {
					int caretpos = sqlEditorPane.getCaretPosition();
					int linenum = sqlEditorPane.getLineOfOffset(caretpos);
					int col = caretpos - sqlEditorPane.getLineStartOffset(linenum);
					colHeader.setText(""+(col+1)+"  ");

				} catch (Exception e2) {
				}
			}
		});

		sqlEditorPane.addKeyListener(new KeyAdapter() {

			@Override
			public void keyTyped(KeyEvent e) {
				char c = e.getKeyChar();
				//System.out.println("typed c="+((int)c)+" '"+c+"' e.isControlDown()="+e.isControlDown());

				boolean keep = true;
				if( e.isControlDown()) {
					// P = 16,  F = 6
					if( c == 6) {// 6 == F
						actionFind();
						keep = false;
					} else if( c == 16 ) { // P
						keep = false;
						Document doc = sqlEditorPane.getDocument();
						int dot = sqlEditorPane.getCaretPosition();
						String left = null;
						String right = null;
						int ch = -1;
						try {right = doc.getText(dot, 1);	ch = right.charAt(0);} catch (BadLocationException e1) {			}
						if( ch != '(' && ch != ')') {
							try {left = doc.getText(dot--, 1);	ch = left.charAt(0);} catch (BadLocationException e1) {			}
						}
						switch (ch) {
						case '(':
							highlightMatching((char)ch, ')', dot+1, 1, doc,e.isShiftDown());
							break;
						case ')':
							highlightMatching((char)ch, '(', dot-1, -1, doc,e.isShiftDown());
							break;

						}
					} else if( c == 15 ) { // O
						actionOpen();
						keep = false;
					}
				} else if(e.isAltDown()) {
					if( c == 102) {// 102 == F
						actionFind();
					}
				}
				if( keep ) {
					super.keyPressed(e);
				} else {
					e.consume();
				}
			}

		});

		RTextScrollPane rsp = new RTextScrollPane(sqlEditorPane);
		rsp.setFoldIndicatorEnabled(true);
		JPanel colHeaderPanel = new JPanel();
		colHeaderPanel.setLayout(new BorderLayout(0, 0));
		colHeader = new JLabel("");
		colHeader.setForeground(Color.GRAY);
		colHeaderPanel.add(colHeader, BorderLayout.WEST);
		rsp.setColumnHeaderView(colHeaderPanel);

		JPanel historyPanel2 = new JPanel();
		colHeaderPanel.add(historyPanel2, BorderLayout.CENTER);
		historyPanel2.setLayout(new BorderLayout(0, 0));

		historyButton = new JButton(""){
			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {

				g.setColor(getBackground());
				//g.fillRect(0, 0, getWidth(), getHeight());
				g.setColor(getForeground());

				double w = getWidth();
				double w2 = w/2;
				double h = getHeight();
				double h_pad=h*0.25;


				GeneralPath path = new GeneralPath();
				path.moveTo(0, h_pad);
				path.lineTo(w, h_pad);
				path.lineTo(w2, h-h_pad);
				path.closePath();
				Graphics2D g2 = (Graphics2D) g;
				g2.fill(path);

			}
		};
		historyButton.setBorder(null);
		historyButton.setBackground(UIManager.getColor("Panel.background"));
		historyButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionHistory();
			}
		});
		historyButton.setPreferredSize(new Dimension(21, 21));
		historyPanel2.add(historyButton, BorderLayout.EAST);

		tabbedPane = new JTabbedPane();
		// the find bar is above the editor, and hidden until it is asked for
		findPanel = new FindPanel(sqlEditorPane, changes -> {
			// so that one Undo takes back a Replace All
			sqlEditorPane.beginAtomicEdit();
			try {
				changes.run();
			} finally {
				sqlEditorPane.endAtomicEdit();
			}
		});
		JPanel editorPanel = new JPanel(new BorderLayout());
		editorPanel.add(findPanel, BorderLayout.NORTH);
		editorPanel.add(rsp, BorderLayout.CENTER);
		tabbedPane.addTab("SQL", editorPanel);
		bindFindKey();
		splitPane_1.setLeftComponent(tabbedPane);
		tabbedPane.setUI ( new MetalTabbedPaneUI ()
		{
			protected MouseListener createMouseListener ()
			{
				return new CustomAdapter ( tabbedPane );
			}
		} );



		final JPopupMenu pu = new JPopupMenu("Actions");

		JMenuItem exportPageMenuItem = new JMenuItem("Export Current Page");
		if( !scrollable ) {
			exportPageMenuItem.setText("Export");
		}

		exportPageMenuItem.addActionListener(new ActionListener() {

			private FileSource lastSaved;

			@Override
			public void actionPerformed(ActionEvent e) {
				FileSource file = FileDialogs.save(ParleySqlApplication.this, null, lastSaved);
				if( file != null ) {
					boolean exists = false;
					try {
						exists = file.exists();
					} catch (IOException e1) {
						logError(e1, "Can't check "+file.getName());
						return;
					}
					if( exists ) {
						int op = JOptionPane.showConfirmDialog(ParleySqlApplication.this, file.getName()+" already exists.  Over write it?");
						if( op != JOptionPane.OK_OPTION) {
							return;
						}
					}
					PrintStream out = null;
					try {
						out = new PrintStream(new BufferedOutputStream(file.getOutputStream()));
						CsvExporter.writeHeader(tmodel, out);
						CsvExporter.writeRows(tmodel, out);
						closeExport(out, file.getName());
						try {
							lastSaved = file.getParentFile();
						} catch (IOException e1) {
							lastSaved = null;
						}
					} catch (Throwable e1) {
						logError(e1, "Can't open file");
					} finally {
						try {
							out.close();
						} catch (Exception e2) {
						}
					}
				}
			}
		});
		pu.add(exportPageMenuItem);
		final JMenuItem exportAllMenuItem = new JMenuItem("Export All");
		exportAllMenuItem.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				actionExport(true);
			}
		});
		if( scrollable) {
			pu.add(exportAllMenuItem);
		}
		JMenuItem i2 = new JMenuItem("Copy");
		i2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				actionCopyTableData();
			}
		});
		pu.add(i2);

		i2 = new JMenuItem("Select Row");
		i2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				table.setColumnSelectionInterval(0, table.getColumnCount()-1);
			}
		});
		pu.add(i2);

		i2 = new JMenuItem("Select Page");
		i2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				table.setRowSelectionInterval(0, table.getRowCount()-1);
				table.setColumnSelectionInterval(0, table.getColumnCount()-1);
			}
		});
		pu.add(i2);


		JMenuItem item = new JMenuItem("Open Chart");
		item.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				actionChart();
			}
		});

		pu.add(item);

		table = new JTable(tmodel);

		table.setColumnSelectionAllowed(true);
		table.setCellSelectionEnabled(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		table.addKeyListener(new KeyListener() {
			char last = 0;

			@Override
			public void keyTyped(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				char c = e.getKeyChar();
				/*
				System.out.println("keyReleased c="+((int)c)+" '"+c+"' e.isControlDown()="+e.isControlDown()
				+"isActionKey="+e.isActionKey()
				+" isAltDown="+e.isAltDown()
				+" isAltGraphDown="+e.isAltGraphDown()
				+" isMetaDown="+e.isMetaDown()
				+" isShiftDown="+e.isShiftDown()
					);
				 */

				if( isMac && (c == 65535 && last == 'c')) {
					actionCopyTableData();
				}
				last = c;
			}

			@Override
			public void keyPressed(KeyEvent e) {


			}
		});

		Popups.onMenuClick(table, e -> {
					MouseEvent evt = SwingUtilities.convertMouseEvent(e.getComponent(), e, ParleySqlApplication.this);
					if (tmodel instanceof PagingModel) {
						PagingModel pm = (PagingModel) tmodel;
						if( pm.getPageCount()<2) {
							exportAllMenuItem.setVisible(false);
							exportAllMenuItem.setEnabled(false);
						} else {
							exportAllMenuItem.setVisible(true);
							exportAllMenuItem.setEnabled(true);
						}
					}
					pu.show(ParleySqlApplication.this, evt.getX(),evt.getY());
		});

		table.setFillsViewportHeight(true);
		table.setOpaque(true);
		table.setAutoCreateRowSorter(true);
		table.setDefaultRenderer(BinaryValue.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void setValue(Object value) {
				super.setValue(value instanceof BinaryValue ? ((BinaryValue) value).preview() : value);
			}
		});
		table.setDefaultRenderer(Time.class, new DefaultTableCellRenderer() {

			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,boolean isSelected, boolean hasFocus, int row, int column) {
				if( value instanceof Time) {
					value = JdbcParameterController.timeFmt.format(JdbcParameterController.objectToDate(value));
				}

				Component ret = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				return ret;
			}
		});
		table.setDefaultRenderer(Timestamp.class, new DefaultTableCellRenderer() {

			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,boolean isSelected, boolean hasFocus, int row, int column) {
				if( value instanceof Time) {
					value = JdbcParameterController.dateTimeFmt.format(JdbcParameterController.objectToDate(value));
				}

				Component ret = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				return ret;
			}
		});

		table.setDefaultRenderer(Date.class, new DefaultTableCellRenderer() {

			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,boolean isSelected, boolean hasFocus, int row, int column) {
				if( value instanceof Time) {
					value = JdbcParameterController.dateFmt.format(JdbcParameterController.objectToDate(value));
				}

				Component ret = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				return ret;
			}
		});


		JScrollPane sp = new JScrollPane(table);
		if (tmodel instanceof PagingModel) {
			sp = ((PagingModel)tmodel).createPagingScrollPaneForTable(table, new PagingListener() {

				@Override
				public void startLodaing(final int page, int max, int row, int pageSize) {
					if( max > 0 ) {
						if( SwingUtilities.isEventDispatchThread()) {
							messageLabel.setText("Loading page "+(page+1)+" of "+((PagingModel)tmodel).getPageCount());
						} else {
							SwingUtilities.invokeLater(new Runnable() {

								@Override
								public void run() {
									messageLabel.setText("Loading page "+(page+1)+" of "+((PagingModel)tmodel).getPageCount());
								}
							});
						}
					}
				}

				@Override
				public void endLoading(final int page,final  int max, int start,final  int end) {
					if( SwingUtilities.isEventDispatchThread()) {
						setPaging();
					}
					if( start != 1 ) {
						start++;
					} 

					if( SwingUtilities.isEventDispatchThread()) {
						messageLabel.setText(pageMessage(page));
					} else {
						//final int fstart = start;
						SwingUtilities.invokeLater(new Runnable() {

							@Override
							public void run() {
								messageLabel.setText(pageMessage(page));
							}
						});
					}
				}
			});
		}

		sp.setViewportView(table);
		JPanel resultPanel = new JPanel();
		resultPanel.setLayout(new BorderLayout(0, 0));
		resultPanel.add(sp);
		splitPane_1.setRightComponent(resultPanel);

		JPanel historyPanel = new JPanel();
		resultPanel.add(historyPanel, BorderLayout.NORTH);
		historyPanel.setLayout(new BorderLayout(0, 0));

		messageLabel = new JLabel("");
		messageLabel.setPreferredSize(new Dimension(400, 14));
		historyPanel.add(messageLabel);


		JPanel pageDetailPanel = new JPanel();
		historyPanel.add(pageDetailPanel, BorderLayout.EAST);


		JPanel pageNavigationPanel = new JPanel();
		pageDetailPanel.add(pageNavigationPanel);

		btnPageToStart = new JButton(""){
			private static final long serialVersionUID = 1L;
			int w = -1;
			int h = getHeight();
			int centerW = w/2;
			int centerh = h/2;
			int oneThird = h/3;

			public void paint(java.awt.Graphics g) {
				//((Graphics2D)g).rotate(Math.toRadians(180),0,0);
				g.setColor(getBackground());

				if( w < 0 ) {
					w = getWidth();
					h = getHeight();
					centerW = w/2;
					centerh = h/2;
					oneThird = h/3;
				}

				g.fillRect(0, 0, w, h);
				g.setColor(getForeground());
				g.drawLine(0, centerh, centerW, oneThird);
				g.drawLine(0, centerh, centerW, h-oneThird);
				g.drawLine(centerW, centerh, w, oneThird);
				g.drawLine(centerW, centerh, w, h-oneThird);

			};
		};
		btnPageToStart.setBackground(UIManager.getColor("Panel.background"));
		btnPageToStart.setPreferredSize(new Dimension(21, 21));
		pageNavigationPanel.add(btnPageToStart);
		btnPageToStart.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseReleased(MouseEvent e) {
				btnPageToStart.setBackground(UIManager.getColor("Panel.background"));
				btnPageToStart.updateUI();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				if( isEnabled()) {
					btnPageToStart.setBackground(Color.lightGray);
					btnPageToStart.updateUI();
				}
			}
		});



		btnPageUp = new JButton(""){
			private static final long serialVersionUID = 1L;
			int w = -1;
			int h = getHeight();
			int centerW = w/2;
			int centerh = h/2;
			int oneThird = h/3;

			public void paint(java.awt.Graphics g) {
				//((Graphics2D)g).rotate(Math.toRadians(180),0,0);
				g.setColor(getBackground());

				if( w < 0 ) {
					w = getWidth();
					h = getHeight();
					centerW = w/2;
					centerh = h/2;
					oneThird = h/3;
				}

				g.fillRect(0, 0, w, h);
				g.setColor(getForeground());
				g.drawLine(0, centerh, centerW, oneThird);
				g.drawLine(0, centerh, centerW, h-oneThird);


				//g.drawLine(centerW, centerh, w, oneThird);
				//g.drawLine(centerW, centerh, w, h-oneThird);

			};
		};
		btnPageUp.setBackground(UIManager.getColor("Panel.background"));
		btnPageUp.setPreferredSize(new Dimension(21, 21));
		pageNavigationPanel.add(btnPageUp);
		btnPageUp.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseReleased(MouseEvent e) {
				btnPageUp.setBackground(UIManager.getColor("Panel.background"));
				btnPageUp.updateUI();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				if( isEnabled()) {
					btnPageUp.setBackground(Color.lightGray);
					btnPageUp.updateUI();
				}
			}
		});

		gotoButton = new JButton(""){
			private static final long serialVersionUID = 1L;
			int w = -1;
			int h = getHeight();
			int centerW = w/2;
			int centerh = h/2;

			public void paint(java.awt.Graphics g) {
				g.setColor(getBackground());

				if( w < 0 ) {
					w = getWidth();
					h = getHeight();
					centerW = w/2;
					centerh = h/2;
				}

				g.fillRect(0, 0, w, h);
				g.setColor(Color.BLUE);
				g.fillOval(centerW-6, centerh-4, centerW, centerW);
			};
		};

		gotoButton.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseReleased(MouseEvent e) {
				gotoButton.setBackground(UIManager.getColor("Panel.background"));
				gotoButton.updateUI();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				gotoButton.setBackground(Color.white);
				gotoButton.updateUI();
			}
		});

		gotoButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionGoTo();
			}
		});
		gotoButton.setBackground(UIManager.getColor("Panel.background"));
		gotoButton.setPreferredSize(new Dimension(21, 21));
		pageNavigationPanel.add(gotoButton);

		btnPageDown = new JButton(""){
			private static final long serialVersionUID = 1L;
			int w = -1;
			int h = getHeight();
			int centerW = w/2;
			int centerh = h/2;
			int oneThird = h/3;

			public void paint(java.awt.Graphics g) {
				g.setColor(getBackground());

				if( w < 0 ) {
					w = getWidth();
					h = getHeight();
					centerW = w/2;
					centerh = h/2;
					oneThird = h/3;
				}

				g.fillRect(0, 0, w, h);
				g.setColor(getForeground());
				g.drawLine(centerW, centerh, 0, oneThird);
				g.drawLine(centerW, centerh, 0, h-oneThird);


				//g.drawLine(w, centerh, centerW, oneThird);
				//g.drawLine(w, centerh, centerW, h-oneThird);

			};
		};
		btnPageDown.setBackground(UIManager.getColor("Panel.background"));
		btnPageDown.setPreferredSize(new Dimension(21, 21));
		pageNavigationPanel.add(btnPageDown);
		btnPageDown.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseReleased(MouseEvent e) {
				btnPageDown.setBackground(UIManager.getColor("Panel.background"));
				btnPageDown.updateUI();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				if( isEnabled()) {
					btnPageDown.setBackground(Color.lightGray);
					btnPageDown.updateUI();
				}
			}
		});


		btnPageToEnd = new JButton(""){
			private static final long serialVersionUID = 1L;
			int w = -1;
			int h = getHeight();
			int centerW = w/2;
			int centerh = h/2;
			int oneThird = h/3;

			public void paint(java.awt.Graphics g) {
				g.setColor(getBackground());

				if( w < 0 ) {
					w = getWidth();
					h = getHeight();
					centerW = w/2;
					centerh = h/2;
					oneThird = h/3;
				}
				g.fillRect(0, 0, w, h);
				g.setColor(getForeground());
				g.drawLine(centerW, centerh, 0, oneThird);
				g.drawLine(centerW, centerh, 0, h-oneThird);


				g.drawLine(w, centerh, centerW, oneThird);
				g.drawLine(w, centerh, centerW, h-oneThird);

			};
		};
		btnPageToEnd.setBackground(UIManager.getColor("Panel.background"));
		btnPageToEnd.setPreferredSize(new Dimension(21, 21));
		pageNavigationPanel.add(btnPageToEnd);
		btnPageToEnd.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseReleased(MouseEvent e) {
				btnPageToEnd.setBackground(UIManager.getColor("Panel.background"));
				btnPageToEnd.updateUI();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				if( isEnabled()) {
					btnPageToEnd.setBackground(Color.lightGray);
					btnPageToEnd.updateUI();
				}
			}
		});

		btnPageDown.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					((PagingModel)tmodel).pageDown();
					setPaging();
				} catch (SQLException e1) {
					logError(e1, "");
				}
			}
		});

		btnPageUp.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					((PagingModel)tmodel).pageUp();
					setPaging();
				} catch (SQLException e1) {
					logError(e1, "");
				}
			}
		});

		btnPageToEnd.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					((PagingModel)tmodel).pageToEnd();
					setPaging();
				} catch (SQLException e1) {
					logError(e1, "");
				}
			}
		});

		btnPageToStart.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					((PagingModel)tmodel).pageToStart();
					setPaging();
				} catch (SQLException e1) {
					logError(e1, "");
				}
			}
		});


		JLabel lblPageSize = new JLabel("Page Size");
		pageDetailPanel.add(lblPageSize);
		lblPageSize.setToolTipText("Control the number of records in memory at one time");

		pageSizeField = new JTextField();
		pageDetailPanel.add(pageSizeField);
		pageSizeField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				actionSetPageSize();
			}
		});
		pageSizeField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSetPageSize();
			}
		});
		pageSizeField.setHorizontalAlignment(SwingConstants.RIGHT);
		if (tmodel instanceof PagingModel) {
			pageSizeField.setText(""+((PagingModel)tmodel).getPageSize());
		}

		pageSizeField.setToolTipText("Control the number of records in memory at one time");
		pageSizeField.setColumns(10);

		if( !scrollable ) {
			lblPageSize.setVisible(false);
			pageSizeField.setVisible(false);
		}


		JSplitPane splitPane_2 = new JSplitPane();
		splitPane_2.setOneTouchExpandable(true);
		splitPane_2.setResizeWeight(0.5);
		splitPane_2.setOrientation(JSplitPane.VERTICAL_SPLIT);
		splitPane.setLeftComponent(splitPane_2);

		JScrollPane scrollPane = new JScrollPane();
		splitPane_2.setLeftComponent(scrollPane);


		//tree.setModel(model);
		DatabaseMutableTreeNode db = new DatabaseMutableTreeNode(c.getName());

		databaseTree = new JTree(db);
		// no icon in front of the names: the theme's looks like a second expand arrow
		databaseTree.setCellRenderer(new DefaultTreeCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
					boolean expanded, boolean leaf, int row, boolean hasFocus) {
				super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
				setIcon(null);
				if( treeLoader != null && treeLoader.isLoading(value) ) {
					setText(value + " (loading...)");
				}
				return this;
			}
		});
		treeLoader = new TreeLoader(databaseTree, Background.metadata(),
				ParleySqlApplication::isUnread, node -> () -> read(node));
		databaseTree.addTreeWillExpandListener(treeLoader);
		actionRefreshMetaData(new TreePath(db));
		// the top line gets an expand arrow like the others
		databaseTree.setShowsRootHandles(true);


		databaseTree.setTransferHandler(new TransferHandler() {

			private static final long serialVersionUID = 1L;

			@Override
			protected Transferable createTransferable(JComponent c) {
				Transferable ret = null;

				try {
					TreePath[] sel = databaseTree.getSelectionPaths();
					// reading a table here would hold up the screen, so there is nothing to drag
					// yet; it can be dragged once it has been read
					if( sel != null && !readForDrag(sel) ) {
						return null;
					}
					if( sel != null ) {
						StringBuffer buff = new StringBuffer();
						SqlNames names = sqlNames != null ? sqlNames : new SqlNames(getConnection().getMetaData());

						for (TreePath tp : sel) {
							Object comp = tp.getLastPathComponent();
							if (comp instanceof SchemaMutableTreeNode) {
								SchemaMutableTreeNode tb = (SchemaMutableTreeNode) comp;
								buff.append(names.name(tb.getSchema().getName()));
							} else if (comp instanceof TableMutableTreeNode) {

								TableMutableTreeNode tb = (TableMutableTreeNode) comp;
								Table table = tb.getTable();
								//Schema s = table.getSchema();

								//String tn = s.getName()+"."+table.getName()+".";
								List<Column> cols = table.getColumns();

								buff.append("\n");
								if( !controlPressed) {
									// build select
									buff.append("SELECT ");
									for (int idx=0,sz=cols.size(); idx < sz; idx++) {
										Column col = cols.get(idx);
										if( idx > 0 ) {
											buff.append(", ");
										}
										buff.append(names.column(col));
									}
									buff.append("\nFROM "+names.table(table));

									StringBuilder where = new StringBuilder();
									for (int idx=0,sz=cols.size(); idx < sz; idx++) {
										Column col = cols.get(idx);
										if( col.isPK()) {
											if( where.length() > 0 ) {
												where.append("\n\tand ");
											}
											where.append(names.column(col)+" = ? ");
										}
									}

									if( where.length() > 0 ) {
										buff.append("\nWHERE " +where);
									}

								} else {
									buff.append(CreateTable.of(table, names));

								}
							} else if (comp instanceof ColumnMutableTreeNode) {
								ColumnMutableTreeNode tb = (ColumnMutableTreeNode) comp;
								Column col = tb.getColumn();
								buff.append(names.column(col));
							} else {
								buff.append("Huh?");
							}
						}

						ret = new StringSelection(buff.toString());
					}
				} catch (Throwable e) {
					LOG.log(System.Logger.Level.WARNING, e.toString(), e);
				}
				return ret != null ? ret : super.createTransferable(c);
			}

			@Override
			public int getSourceActions(JComponent c) {
				return COPY;
			}



		});

		databaseTree.setDragEnabled(true);

		final JPopupMenu autoMenu = new JPopupMenu();

		Popups.onMenuClick(databaseTree, e -> {

					autoMenu.removeAll();
					int x = e.getX();
					int y = e.getY();
					final TreePath path = databaseTree.getPathForLocation(x,y);
					if( path != null ) {
						databaseTree.setSelectionPath(path);

						Object last = path.getLastPathComponent();
						if(isRefreshCandidate(path)) {
							//  refresh always available
							JMenuItem refreshItem = new JMenuItem("Refresh");
							refreshItem.addActionListener(new ActionListener() {

								@Override
								public void actionPerformed(ActionEvent e) {
									actionRefreshMetaData(path);
								}
							});
							autoMenu.add(refreshItem);
						}
						if (last instanceof TableMutableTreeNode) {
							TableMutableTreeNode tn = (TableMutableTreeNode) last;
							final Table t = tn.getTable();
							final boolean isAuto = autoCompleteTables.contains(t.getFullName());


							JMenuItem autoItem = new JMenuItem(isAuto ?"Remove from auto complete":"Add to auto complete");
							autoItem.addActionListener(new ActionListener() {

								@Override
								public void actionPerformed(ActionEvent e) {
									if( isAuto ) {
										autoCompleteTables.remove(t.getFullName());
									} else {
										autoCompleteTables.add(t.getFullName());
									}
									StringBuilder buf = new StringBuilder();
									for (int idx = 0,sz=autoCompleteTables.size(); idx < sz; idx++) {
										if( idx>0) {
											buf.append(',');
										}
										buf.append(autoCompleteTables.get(idx));
									}
									try {
										prefsx.put(getConnection().getName()+PREF_AUTO_COMPLETE, buf.toString());
									} catch (SQLException e1) {
										logError(e1, "Set preferences");
									}
									prefsx.write();
									docreateAutoCompleteInBackgroung();

								}
							});
							autoMenu.add(autoItem);
						}
					}
					if( autoMenu.getComponentCount() > 0 ) {
						autoMenu.show(databaseTree, x, y);
					}
		});

		scrollPane.setViewportView(databaseTree);

		JPanel dashbordPanel = new JPanel();
		dashbordPanel.setPreferredSize(new Dimension(300, 100));
		splitPane_2.setRightComponent(dashbordPanel);
		dashbordPanel.setLayout(new BorderLayout(0, 0));

		jdbcParameterPanel = new JdbcParameterPanel(con.getName());
		dashbordPanel.add(jdbcParameterPanel, BorderLayout.CENTER);
		originalSettings = settingsText();


		JPanel northPanel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) northPanel.getLayout();
		flowLayout.setAlignment(FlowLayout.LEFT);
		contentPane.add(northPanel, BorderLayout.NORTH);

		StandardMenus menus = new StandardMenus("Parley SQL")
				.about(this::showAbout)
				.settings(() -> Look.showSettings(this))
				.quit(ParleySqlApplication::okToQuit);

		JMenu mnFile = menus.file;

		JMenuItem mntmNew = new JMenuItem("New");
		mntmNew.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionNew();
			}
		});
		mnFile.add(mntmNew);


		JMenuItem mntmOpen = new JMenuItem("Open");
		mntmOpen.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionOpen();
			}
		});
		mnFile.add(mntmOpen);
		createRecentMenu();
		mnFile.add(openRecentMenu);
		JMenuItem mntmSave = new JMenuItem("Save");
		mntmSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSave();
			}
		});
		// Command on the Mac, Control elsewhere
		mntmSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
				Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
		mnFile.add(mntmSave);

		JMenuItem mntmSaveAs = new JMenuItem("Save As");
		mntmSaveAs.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionSaveAs();
			}
		});
		mnFile.add(mntmSaveAs);

		mntmRevertFile = new JMenuItem("Revert File");
		mntmRevertFile.setEnabled(false);

		mntmRevertFile.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionRevert();
			}
		});
		mnFile.add(mntmRevertFile);

		//JSeparator separator = new JSeparator();
		//mnFile.add(separator);

		JMenu mnEdit = menus.edit;

		JMenuItem mntmFormat = new JMenuItem("Format SQL");
		// Control on every system, the Mac too
		mntmFormat.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK));
		mntmFormat.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionFormat();
			}
		});
		mnEdit.add(mntmFormat);

		JMenu mnLibrary = new JMenu("Library");

		JMenuItem mntmNewLibrary = new JMenuItem("New");
		mntmNewLibrary.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionNewLibrary();
			}
		});
		mnLibrary.add(mntmNewLibrary);

		JMenuItem mntmOpenLibrary = new JMenuItem("Open");
		mntmOpenLibrary.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionOpenLibrary();
			}
		});
		mnLibrary.add(mntmOpenLibrary);



		JMenu databaseMenu = new JMenu("Database");

		JMenuItem mntmNewWindow = new JMenuItem("New Window");
		mntmNewWindow.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					actionOpenWindow(getConnection());
				} catch (SQLException e1) {
					LOG.log(System.Logger.Level.WARNING, e1.toString(), e1);
				}
			}
		});

		databaseMenu.add(mntmNewWindow);

		JMenuItem mntmNewDatabaseWindow = new JMenuItem("New Connection");
		mntmNewDatabaseWindow.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionNewConnection();
			}
		});

		databaseMenu.add(mntmNewDatabaseWindow);

		JMenuItem mntmEditKeepalive = new JMenuItem("Edit keep alive");
		mntmEditKeepalive.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				LOG.log(System.Logger.Level.DEBUG, "Calling edit ");
				actionEditKeepalive();
			}
		});

		databaseMenu.add(mntmEditKeepalive);


		// File gets Exit and Help gets About here; on a Mac they go to the application menu
		menus.install(this, mnLibrary, databaseMenu);

		JButton btn = new JButton("Expand SQL");
		northPanel.add(btn);
		btn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				actionExpandSql();
			}
		});

		execButton = new JButton("Execute");
		northPanel.add(execButton);
		JButton chartButton = new JButton("Chart...");
		chartButton.setToolTipText("Draw a chart of the query result");
		chartButton.addActionListener(e -> actionChart());
		northPanel.add(chartButton);
		execButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				actionExecute();
			}
		});

		//  Thread to update the title
		new NamedThreadFactory("parley-sql-title").newThread(new Runnable() {

			@Override
			public void run() {
				while(true) {
					try {
						Thread.sleep(5000);
					} catch (InterruptedException e) {
					}
					SwingUtilities.invokeLater(new Runnable() {						
						@Override
						public void run() {
							updateTitle();							
						}
					});

				}

			}
		}).start();

		postInit();
	}


	/**
	 * Command-F on a Mac, Control-F elsewhere, wherever the cursor is in the window.  As the key
	 * goes down: a Mac often doesn't report a key coming up while Command is held.
	 */
	private void bindFindKey() {
		KeyStroke find = KeyStroke.getKeyStroke(KeyEvent.VK_F, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
		getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(find, "find");
		sqlEditorPane.getInputMap().put(find, "find");
		javax.swing.Action show = new javax.swing.AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				// the find bar is with the editor, on the first tab
				tabbedPane.setSelectedIndex(0);
				actionFind();
			}
		};
		getRootPane().getActionMap().put("find", show);
		sqlEditorPane.getActionMap().put("find", show);
	}

	protected void actionFind() {
		findPanel.showPanel(false);
	}

	protected void actionCopyTableData() {
		String data = getData();
		StringSelection stringSelection = new StringSelection(data);
		Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
		clipboard.setContents(stringSelection, ParleySqlApplication.this);

	}

	protected void actionEditKeepalive() {
		LOG.log(System.Logger.Level.DEBUG, "In actionEditKeepalive");
		try {
			KeepaliveEditDialog d = new KeepaliveEditDialog();
			d.setLocationRelativeTo(null);
			d.showDialog(getConnection());

		} catch (Exception e) {
			logError(e, "Open new keepalive edit dialog");
		}

	}

	protected void actionNewConnection() {
		try {
			JarFileProfileDialog d = new JarFileProfileDialog();
			d.setLocationRelativeTo(null);
			JarFileProfile myconfig = d.showDialog();
			if( myconfig != null ) {
				try {
					myconfig.connect();
					actionOpenWindow(myconfig);	
				} catch(Exception e) {
					logError(e, "Can't connect to "+myconfig.getName());
				}
			}
		} catch (Exception e) {
			logError(e, "Open new connection");
		}
	}

	private void openLibrary(FileSource file) {
		try {
			if( file.exists()) {
				final LibraryPanel panel = new LibraryPanel();
				panel.setFile(file);
				libraries.add(panel);
				final int index = tabbedPane.getTabCount();
				final String name = file.getName(); 
				tabbedPane.addTab(name, panel);
				tabbedPane.setSelectedIndex(index);
				saveLibraryPrefs();
				panel.addPropertyChangeListener(LibraryPanel.PROPERTY_NAME_CHANGED, new PropertyChangeListener() {
					@Override
					public void propertyChange(PropertyChangeEvent evt) {
						tabbedPane.setTitleAt(tabbedPane.indexOfComponent(panel), evt.getNewValue().toString());
						saveLibraryPrefs();
					}
				});

			}
		} catch (IOException e) {
			logError(e, "Can't open library");
		}
	}


	protected void actionNewLibrary() {
		final LibraryPanel panel = new LibraryPanel();
		libraries.add(panel);
		final int index = tabbedPane.getTabCount();
		tabbedPane.addTab("New", panel);
		tabbedPane.setSelectedIndex(index);
		panel.addPropertyChangeListener(LibraryPanel.PROPERTY_NAME_CHANGED, new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				tabbedPane.setTitleAt(tabbedPane.indexOfComponent(panel), evt.getNewValue().toString());
				saveLibraryPrefs();
			}
		});

	}


	protected void saveLibraryPrefs() {
		prefsLibrary.clearAll();
		for(int idx=0,sz=libraries.size(); idx < sz; idx++) {
			LibraryPanel l = libraries.get(idx) ;
			if( l != null ) {
				FileSource f = l.getFile();
				if( f != null ) {
					prefsLibrary.put(""+idx,f.getAbsolutePath());
				}
			}
		}
		prefsLibrary.write();
	}


	protected void actionOpenLibrary() {
		FileSource file = FileDialogs.open(this, null, libDir);
		if( file != null ) {
			try {
				if( file.exists()) {
					openLibrary(file);
					libDir = file.getParentFile();
				}
			} catch (IOException e) {
				logError(e, "Can't open library");
			}
		}
	}

	protected void actionHistory() {
		HistoryDialog d = new HistoryDialog();
		d.setLocationRelativeTo(historyButton);
		String tmp = d.showDialog(prefsHistory);

		if( tmp != null ) {
			sqlEditorPane.insert(tmp, sqlEditorPane.getCaretPosition());
		}

	}

	private void postInit() throws SQLException {
		setPaging();
		prefsHistory = new History(PREF_HISTORY+"_"+getConnection().getName());
		prefsLibrary = Preferences.userNodeForPackage(PREF_LIBRARY+"_"+getConnection().getName());

		//  load libraries
		for(String key: prefsLibrary.getKeys()) {
			try {
				openLibrary(FileSource.of(prefsLibrary.get(key, null)));
			} catch (IOException e) {
				logError(e, "Can't open library");
			}
		}
		tabbedPane.setSelectedIndex(0);
		NamedExecutors.start("parley-sql-keepalive", keepalive);
		createAutoComplete();
	}


	protected void actionGoTo() {
		gotoDialog.setLocationRelativeTo(gotoButton);
		int pg = gotoDialog.show(((PagingModel)tmodel).getPageOffset(), ((PagingModel)tmodel).getPageCount());
		if( pg >=0 ) {
			try {
				((PagingModel)tmodel).gotoPage(pg);
			} catch (SQLException e) {
				logError(e, "");
			}
		}

	}

	protected void actionExport(boolean exportAll) {
		FileSource file = FileDialogs.save(this, lastExported, null);
		if( file != null ) {
			boolean exists = false;
			try {
				exists = file.exists();
			} catch (IOException e) {
				logError(e, "Can't check "+file.getName());
				return;
			}
			if( exists ) {
				int op = JOptionPane.showConfirmDialog(ParleySqlApplication.this, file.getName()+" already exists.  Over write it?");
				if( op != JOptionPane.OK_OPTION) {
					return;
				}
			}

			PrintStream out = null;
			try {
				out = new PrintStream(new BufferedOutputStream(file.getOutputStream()));
				CsvExporter.writeHeader(tmodel, out);

				if( exportAll && (tmodel instanceof PagingModel)) {
					exportAll(out, file.getName());
				} else {
					CsvExporter.writeRows(tmodel, out);
				}
				lastExported = file;
			} catch(Throwable e) {
				logError(e, "");
			} finally{
				if(!( exportAll && (tmodel instanceof PagingModel))){
					if( out != null ) {
						closeExport(out, file.getName());
					}
				}
			}
		}

	}

	private void exportAll(final PrintStream out, final String name) throws SQLException {
		if (tmodel instanceof PagingModel) {
			final PagingModel pm = (PagingModel) tmodel;
			final int max = pm.getRealRowCount();
			final int inc = Math.max(1, max/100);
			final ProgressMonitor monitor = new ProgressMonitor(this,"","",0,max);
			monitor.setMillisToDecideToPopup(1000);
			monitor.setProgress(0);
			// the export runs in the background; the window may only be changed from the UI thread
			final ProgressMonitorUpdater progress = new ProgressMonitorUpdater(monitor);

			Background.run(new Runnable() {

				@Override
				public void run() {
					ResultSet rs = pm.getResultSet();
					// hold the cursor lock so paging can't move the cursor during the export
					try {
						if( rs == null ) {
							// the last statement was an update: there are no rows to export
							return;
						}
						synchronized (pm.getCursorLock()) {
							CsvExporter.writeAll(rs, out, row -> {
								if( row % inc == 0 || row == 1) {
									progress.setProgress(row);
									double per = ((double)row / (double)max) * 100.0;
									String note = String.format("%2.0f%%",per);
									SwingUtilities.invokeLater(() -> monitor.setNote(note));
								}
								return !progress.isCanceled();
							});
						}

					} catch( Throwable e ) {
						logError(e, "");
					} finally {
						closeExport(out, name);
						SwingUtilities.invokeLater(monitor::close);
					}
				}
			});

		} else {
			CsvExporter.writeRows(tmodel, out);
		}
	}

	/** Closes the file, and says so if any of it could not be written: a PrintStream doesn't throw. */
	private void closeExport(PrintStream out, String name) {
		out.close();
		if( out.checkError()) {
			logError(new IOException("Write failed"), "The export to "+name+" is incomplete");
		}
	}

	protected void actionSetPageSize() {
		try {
			if (tmodel instanceof PagingModel) {
				PagingModel paging = (PagingModel)tmodel;
				int size;
				try {
					size = Integer.parseInt(pageSizeField.getText().trim());
				} catch (NumberFormatException e) {
					size = 0;
				}
				if( size < 1 ) {
					// put it back first: the message takes the focus, which sets the size again
					pageSizeField.setText(""+paging.getPageSize());
					JOptionPane.showMessageDialog(this, "The page size must be a whole number, 1 or more.",
							"Page Size", JOptionPane.ERROR_MESSAGE);
					return;
				}
				paging.setPageSize(size);
				config.setPageSize(((PagingModel)tmodel).getPageSize());
				savePref();
				setPaging();
			}
		} catch (Exception e) {
			logError(e, "");
		}
	}

	private void savePref() {
		try {
			Configuration.getInstance().save();
		} catch (IOException e) {
			logError(e, "Problem saving configuration");
		}

	}

	private void preInit() throws SQLException {
		try {
			dir = FileSource.of(prefsx.get(getDirPrefName(), defaultSqlDir));
		} catch (IOException e) {
			// the file dialogs then start in their own default folder
			dir = null;
		}

		config = Configuration.getInstance(); 

		if (tmodel instanceof PagingModel) {
			((PagingModel)tmodel).setPageSize(config.getPageSize());
		}
	}

	protected void actionFormat() {
		String str = sqlEditorPane.getText();
		sqlEditorPane.setText(FullFormatSQL.format(str));
	}

	protected boolean isRefreshCandidate(TreePath path) {
		boolean ret = false;
		Object last = path.getLastPathComponent();


		if (last instanceof SchemaMutableTreeNode) {	
			ret = true;
		} else if (last instanceof TableMutableTreeNode) {
			ret = true;
		} else if (last instanceof DatabaseMutableTreeNode) {
			ret = true; 
		} 

		return ret;
	}

	/** Reads the node's part of the database again, away from the screen thread. */
	protected void actionRefreshMetaData(TreePath path) {
		Object last = path.getLastPathComponent();
		if( treeLoader.isLoading(last) ) {
			return;
		}
		DefaultTreeModel model = (DefaultTreeModel)databaseTree.getModel();
		boolean root = last instanceof DatabaseMutableTreeNode;
		boolean wasOpen = root || databaseTree.isExpanded(path);
		if( !root ) {
			// closed, the tree doesn't ask for the children while they are replaced
			databaseTree.collapsePath(path);
			// forgets that it was open: a node that was is asked for its children when painted
			model.reload((TreeNode) last);
		}
		treeLoader.load(path, () -> reread(last), () -> {
			model.reload((TreeNode) last);
			if( wasOpen && !isUnread(last) ) {
				databaseTree.expandPath(path);
			}
		});
	}

	/** Whether what is under a node of the database tree is still to be read. */
	private static boolean isUnread(Object node) {
		if( node instanceof SchemaMutableTreeNode ) {
			return ((SchemaMutableTreeNode)node).getTables() == null;
		}
		return node instanceof TableMutableTreeNode && ((TableMutableTreeNode)node).getCols() == null;
	}

	/** Reads what is under a node: counting its children does that. */
	private void read(Object node) throws SQLException {
		((TreeNode)node).getChildCount();
		if( node instanceof TableMutableTreeNode ) {
			// SQL made by dragging the table needs the key too
			((TableMutableTreeNode)node).getTable().getPrimaryKey();
		}
	}

	/** True if every selected table has been read; starts reading those that haven't. */
	private boolean readForDrag(TreePath[] selected) {
		boolean ready = true;
		for (TreePath path : selected) {
			if( path.getLastPathComponent() instanceof TableMutableTreeNode ) {
				Table table = ((TableMutableTreeNode)path.getLastPathComponent()).getTable();
				if( !table.isRead() ) {
					ready = false;
					treeLoader.load(path, () -> {
						table.getColumns();
						table.getPrimaryKey();
					}, () -> { });
				}
			}
		}
		return ready;
	}

	private void reread(Object node) throws SQLException {
		if( node instanceof SchemaMutableTreeNode ) {
			((SchemaMutableTreeNode)node).refresh();
		} else if( node instanceof TableMutableTreeNode ) {
			((TableMutableTreeNode)node).refresh();
			((TableMutableTreeNode)node).getTable().getPrimaryKey();
		} else if( node instanceof DatabaseMutableTreeNode ) {
			try {
				sqlNames = new SqlNames(getConnection().getMetaData());
				((DatabaseMutableTreeNode)node).refresh(getConnection());
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> logError(e, "Reading the database"));
			}
		}
	}

	protected void actionRevert() {
		try {
			if(file != null && file.exists()) {
				load(file);
			}
		} catch (IOException e) {
			logError(e, "Can't revert "+file);
		}
	}

	protected void actionExpandSql() {
		try {
			String sql = expand(false);
			ExpandedSqlFrame frame = new ExpandedSqlFrame(sql);
			frame.setVisible(true);
		} catch (Exception e1) {
			logError(e1, "Expanding SQL");
		}
	}

	/** Ctrl-Enter: runs the selection, or the block of text the cursor is in. */
	private void runAtCursor() {
		if( sqlEditorPane.getSelectedText() == null ) {
			int[] block = TextBlock.around(sqlEditorPane.getText(), sqlEditorPane.getCaretPosition());
			if( block == null ) {
				// nothing selected would run the whole editor
				return;
			}
			sqlEditorPane.select(block[0], block[1]);
		}
		execute();
	}

	protected void actionExecute() {
		if(execButton.getText().equals("Cancel")) {
			shouldExecute();
		} else {
			execute();
		}		
	}

	protected void actionNew() {
		if( hasUnsavedEdits() && JOptionPane.showConfirmDialog(this," There are unsaved changes.\nDo you want to discard them?") != JOptionPane.OK_OPTION) {
			return;
		}
		file = null;
		windowsLineEndings = false;
		mntmRevertFile.setEnabled(false);
		sqlEditorPane.setText("");
		originalText = "";
		// the parameters and Replace entries stay, as the starting point for the new SQL
		originalSettings = settingsText();
		setTitle("New Sql");		
	}

	/*
	 * Expand any include statements
	 */
	protected String expand(boolean verbose) throws Exception {
		return expand(sqlEditorPane.getText(),verbose);
	}

	/*
	 * Expand any include statements
	 */
	protected String expand(final String sql,boolean verbose) throws Exception {

		Background.run(new Runnable() {

			@Override
			public void run() {
				String mySql = sql.trim();
				prefsHistory.addOrUpdate(mySql);
				prefsHistory.save();
			}

		});

		final String macros = getMacroString();
		String ret = macros+sql;
		ret = SqlExpander.include(ret, fn -> {
			// read file
			FileSource myfile = FileSource.of(fn);
			if( !myfile.exists() && file != null) {
				myfile = file.getParentFile().getChild(fn);
				if( !myfile.exists()) {
					FileSource[] lst = file.getParentFile().listFiles(
							(FileSourceFilter) f -> f.getName().startsWith(fn) && f.getName().endsWith(".sql"));
					if( lst.length == 1) {
						myfile = lst[0];
					} else {
						//JOptionPane.showMessageDialog(this, "I can't file file named "+fn, "Error", JOptionPane.ERROR_MESSAGE);
						throw new IOException("I can't find file named "+fn);
					}

				}				
			}
			return readFile(myfile);
		});


		if( jdbcParameterPanel.getJdbcMacroController().isEnabled() ) {
			for(SerchAndReplaceMacro m : jdbcParameterPanel.getJdbcMacroController().getMacros() ) {
				ret = SqlExpander.replace(macroPattern(m.target), ret, m.value);
			}
		}

		ret = executeVelocity(ret, macros);
		// reduce size
		/*
		String [] parts = ret.split("\n");
		StringBuilder tmp = new StringBuilder();
		for(String line : parts) {
			line = line.trim();
			if( !line.isEmpty()) {
				tmp.append(line);
				tmp.append('\n');
			}
		}
		ret = tmp.toString();
		 */
		if( verbose) {
			LOG.log(System.Logger.Level.DEBUG, String.valueOf(ret));
		}
		return ret;

	}


	private String getMacroString() {
		StringBuilder ret = new StringBuilder();
		for(LibraryPanel l : libraries) {
			for(us.bringardner.parley.sql.library.Macro m : l.getLibrary().getMacros()) {
				//  make sure the body is not empty
				if( m.isValid() ) { 
					ret.append(m.toString());
					ret.append('\n');
				}
			}
		}

		return ret.toString();//+"\n";
	}

	private final Map<String, Pattern> macroPatterns = new HashMap<>();
	private VelocityEngine cachedEngine;
	private String cachedEngineMacros;

	private synchronized Pattern macroPattern(String regex) {
		Pattern ret = macroPatterns.get(regex);
		if( ret == null ) {
			ret = Pattern.compile(regex);
			macroPatterns.put(regex, ret);
		}
		return ret;
	}

	private static VelocityEngine newVelocityEngine() throws Exception {
		VelocityEngine ve = new VelocityEngine();
		ve.setProperty(RuntimeConstants.RUNTIME_LOG_LOGSYSTEM_CLASS, "org.apache.velocity.runtime.log.NullLogChute" );
		ve.init();
		return ve;
	}

	/**
	 * Initializing an engine is expensive, so one is reused while the library macros stay the
	 * same.  Inline #macro definitions are global to an engine and the first definition wins, so
	 * SQL that defines its own macros always gets a fresh engine.
	 */
	private synchronized VelocityEngine getVelocityEngine(String template, String macros) throws Exception {
		if( !template.startsWith(macros) || countOccurrences(template, "#macro") != countOccurrences(macros, "#macro") ) {
			return newVelocityEngine();
		}
		if( cachedEngine == null || !macros.equals(cachedEngineMacros) ) {
			cachedEngine = newVelocityEngine();
			cachedEngineMacros = macros;
		}
		return cachedEngine;
	}

	private static int countOccurrences(String text, String find) {
		int count = 0;
		for(int idx = text.indexOf(find); idx >= 0; idx = text.indexOf(find, idx+find.length())) {
			count++;
		}
		return count;
	}

	/** Velocity directives that mean the user really intends to use Velocity in the SQL. */
	private static final Pattern VELOCITY_DIRECTIVE = Pattern.compile(
			"#(set|if|elseif|else|foreach|macro|end|stop|break|evaluate|define|parse|include)\\b");
	private static final String VELOCITY_HASH = "jdbcToolHash";

	/**
	 * Velocity is only applied when library macros are loaded or the SQL uses a Velocity
	 * directive; otherwise the text is sent to the database untouched so characters such
	 * as '\\', '$' and '#' keep their SQL meaning.
	 */
	private String executeVelocity(String templateStr, String macros) throws Exception {
		if( macros.isEmpty() && !VELOCITY_DIRECTIVE.matcher(templateStr).find() ) {
			return templateStr;
		}

		// protect ##temp tables from being parsed as a Velocity comment (lines starting with ## stay comments)
		StringBuilder protectedText = new StringBuilder();
		boolean atLineStart = true;
		for (int idx = 0; idx < templateStr.length(); idx++) {
			char c = templateStr.charAt(idx);
			if( c == '#' && !atLineStart && templateStr.startsWith("##", idx)
					&& idx+2 < templateStr.length()
					&& (Character.isLetter(templateStr.charAt(idx+2)) || templateStr.charAt(idx+2)=='_')) {
				protectedText.append("${"+VELOCITY_HASH+"}${"+VELOCITY_HASH+"}");
				idx++;
				continue;
			}
			if( c == '\n' ) {
				atLineStart = true;
			} else if( !Character.isWhitespace(c) ) {
				atLineStart = false;
			}
			protectedText.append(c);
		}

		StringWriter swOut = new StringWriter();
		VelocityEngine ve = getVelocityEngine(templateStr, macros);
		VelocityContext context = new VelocityContext();
		context.put(VELOCITY_HASH, "#");

		// Failures must propagate: returning partially merged SQL could execute a truncated statement.
		ve.evaluate( context, swOut, "Parley SQL", protectedText.toString());

		return swOut.toString();
	}

	protected String getData() {
		StringBuilder buf = new StringBuilder();
		int[] rows = table.getSelectedRows();
		if( rows != null && rows.length>0) {
			int[] cols = table.getSelectedColumns();
			for (int row = 0; row < rows.length; row++) {
				for (int col = 0; col < cols.length; col++) {
					if( col>0) {
						buf.append(",");
					}
					Object val = table.getValueAt(rows[row], cols[col]);
					if( val != null ) {
						buf.append(val.toString().trim());	
					}
				}
				if( row < rows.length-1) {
					buf.append("\n");
				}
			}

		} else {
			//System.out.println("No selection");
		}

		return buf.toString();
	}


	protected void actionSaveAs() {
		FileSource tmp = FileDialogs.save(this, file, dir);
		if( tmp != null ) {
			write(tmp);
			file = tmp;
			mntmRevertFile.setEnabled(true);
			try {
				setDir(tmp.getParentFile());
			} catch (IOException e) {
				logError(e, "Can't remember the folder");
			}
			addRecent(file);
		}
	}


	private void addRecent(FileSource recent) {
		if( recentMenu != null ) {
			try {
				recentMenu.addRecent(recent);
			} catch (IOException e) {
				logError(e, "Can't save the recent files");
			}
		}
		setTitle(file == null ? "" : file.getName());
	}

	private String getDirPrefName() {
		return PREF_LAST_DIR+"_"+con == null ? "":con.getName();
	}

	private void setDir(FileSource parentFile) {
		this.dir = parentFile;
		prefsx.put(getDirPrefName(), dir.getAbsolutePath());
		prefsx.write();
	}

	private void write(FileSource tmp) {
		PrintStream out = null;
		try {
			out = new PrintStream(new BufferedOutputStream(tmp.getOutputStream()));
			String text = sqlEditorPane.getText();
			out.write(LineEndings.apply(text, windowsLineEndings).getBytes());
			Parameter[] par = jdbcParameterPanel.getJdbcParameterController().getParameters();
			SerchAndReplaceMacro[] macros = jdbcParameterPanel.getJdbcMacroController().getMacros();
			if( par.length > 0 || macros.length > 0 ) {
				out.print(LineEndings.apply("\n"+SettingsBlock.write(par, macros), windowsLineEndings));
			}
			// a PrintStream keeps its errors to itself: only what was written is saved
			out.close();
			if( out.checkError()) {
				throw new IOException("The file could not be written");
			}
			originalText = text;
			originalSettings = settingsText();
			setTitle(tmp.getName());
		} catch (IOException e) {
			logError(e, "Can't save to "+tmp);
		} finally {
			try {
				out.close();
			} catch (Exception e2) {
			}
		}
	}


	protected void actionSave() {
		if( file == null ) {
			actionSaveAs();
		} else {
			write(file);
		}

	}


	protected void actionOpen() {

		if( hasUnsavedEdits()) {
			if( JOptionPane.showConfirmDialog(this," There are unsaved changes.\nDo you want to discard them?") != JOptionPane.OK_OPTION) {
				return;
			}
		}

		FileSource tmp = FileDialogs.open(this, file, dir);
		if( tmp != null ) {
			load(tmp);
		}

	}


	private void load(FileSource tmp) {
		try {
			String text = readFile(tmp);
			windowsLineEndings = LineEndings.isWindows(tmp);
			SettingsBlock.Saved saved = null;
			try {
				saved = SettingsBlock.read(text);
			} catch (RuntimeException e) {
				// leave all of it in the editor, where it can be put right
				logError(e, "Can't read the parameters saved in "+tmp.getName());
			}
			// files saved earlier have their settings in -- lines
			String [] lines = saved == null ? text.split("[\n]") : new String[0];
			JdbcParameterController parameters = jdbcParameterPanel.getJdbcParameterController();
			parameters.clear();
			MacroController macros = jdbcParameterPanel.getJdbcMacroController();
			if( !macros.freeze()) {
				macros.clear();
			}
			StringBuilder buf = new StringBuilder();
			boolean proc = false;
			boolean mproc = false;
			for (int idx = 0; idx < lines.length; idx++) {
				// saving put a line break between the SQL and the first section: take it off again
				if( !proc && !mproc && buf.length() > 0
						&& (lines[idx].equals(PARAMETER_INDICATOR) || lines[idx].equals(MACRO_INDICATOR))) {
					buf.setLength(buf.length()-1);
				}
				if( lines[idx].equals(PARAMETER_INDICATOR)) {
					proc = true;
				} else if( lines[idx].equals(MACRO_INDICATOR)) {
					mproc = true;
					proc = false;
				} else if( proc ) {
					//  add parameter
					parameters.addParameter(lines[idx]);
				} else if( mproc ) {
					// add macro
					if( !macros.freeze()) {
						macros.addMacro(lines[idx]);
					}
				} else {
					buf.append(lines[idx]);
					buf.append('\n');
				}
			}
			if( saved != null ) {
				for (String[] parameter : saved.parameters) {
					parameters.addParameter(parameter[0], parameter[1]);
				}
				if( !macros.freeze()) {
					for (String[] entry : saved.replace) {
						macros.addMacro(entry[0], entry[1]);
					}
				}
				buf.append(saved.sql);
			}
			originalText = buf.toString(); 
			sqlEditorPane.setText(originalText);
			originalSettings = settingsText();
			file = tmp;
			mntmRevertFile.setEnabled(true);

			addRecent(tmp);
			setDir(tmp.getParentFile());
			rows = new ArrayList<>();
			shownData = null;
			table.updateUI();
			setTitle(file.getName());
		} catch (IOException e) {
			logError(e,"Can't read "+tmp);
		}


	}

	private void logError(Throwable error, String title) {
		//	error.printStackTrace();
		JOptionPane.showMessageDialog(this, error.toString(), title, JOptionPane.ERROR_MESSAGE);

	}


	@Override
	public void lostOwnership(Clipboard clipboard, Transferable contents) {

	}

	private boolean shouldExecute() {
		if( exe != null && !exe.done && exe.stmt != null) {
			int op = JOptionPane.showConfirmDialog(this, "Do you want to cancel the current query");
			if( op != JOptionPane.OK_OPTION) {
				return false;
			}

			// it may have finished while the question was on screen
			if( exe != null && !exe.done ) {
				exe.cancel();
				exe = null;
			}
		}

		return true;
	}

	protected void execute() {

		if( !shouldExecute()) {
			return;
		}
		String sql = null;
		sql = sqlEditorPane.getSelectedText();


		try {
			if( sql == null || sql.length()==0) {
				sql = expand(false);
			} else {
				sql = expand(sql,false);
			}

			if( sql == null ) {
				return;
			}
			sql = sql.trim();
			if( sql.length()==0) {
				return;
			}

			// Only a chart comment: draw the result that is there, and run nothing.
			PlotContext chart = new PlotContext();
			if( hasNoSql(lookForPlot(sql, chart)) && chart.data != null ) {
				ChartData data = currentChartData();
				if( data == null ) {
					chartMessage("There is no result to chart yet. Run the query first.");
				} else {
					showPlot(data, chart);
				}
				return;
			}

			// this will strip out any comments so I can look for plot without worrying about comments.
			final String mySql = sql;//JdbcToolVisitor.extractSql(sql);
			rows = new ArrayList<>();
			tableModelHeaders = new String[] {"Running"};
			tmodel.fireTableStructureChanged();
			execButton.setText("Cancel");

			final Executor myExe = new Executor();
			exe = myExe;
			final long start = System.currentTimeMillis();

			// execute the sql in a separate thread
			Background.run(new Runnable() {

				@Override
				public void run() {
					try {
						myExe.execute(mySql);
					} finally {
						myExe.done = true;
					}
				}
			});

			// Show the elapsed time and wait (on the event thread, no extra thread) for the execution to finish.
			final SimpleDateFormat fmt = new SimpleDateFormat("mm : ss.SSS ");
			final javax.swing.Timer monitor = new javax.swing.Timer(100, null);
			monitor.addActionListener(new ActionListener() {

				@Override
				public void actionPerformed(ActionEvent e) {
					if( exe != myExe ) {
						// canceled (exe == null) or replaced by a newer execution (which has its own monitor)
						monitor.stop();
						if( exe == null ) {
							finishExecute(null, mySql, start, fmt);
						}
					} else if( myExe.done ) {
						monitor.stop();
						finishExecute(myExe, mySql, start, fmt);
					} else {
						messageLabel.setText(fmt.format(new Date(System.currentTimeMillis()-start)));
					}
				}
			});
			monitor.start();
		} catch (Exception e) {
			logError(e, "Can't expand SQL");
			return;
		}


	}

	private String pageMessage(int page) {
		PagingModel model = (PagingModel)tmodel;
		String msg = "Page "+page+" of "+model.getPageCount();
		if( model.isTruncated() ) {
			msg += " (limited to first "+model.getRealRowCount()+" rows)";
		}
		return msg;
	}

	private void finishExecute(Executor result, String mySql, long start, SimpleDateFormat fmt) {
		execButton.setText("Execute");

		shownData = result == null ? null : result.chartData;
		if( result != null && result.myrows != null) {
			rows = result.myrows;
		} else {
			rows = new ArrayList<>();
		}

		if( result != null && result.myheaders != null ) {
			tableModelHeaders = result.myheaders;
		} else {
			tableModelHeaders = new String[0] ;
		}
		if( result != null && result.mytypes != null ) {
			types = result.mytypes;
		} else {
			types = new Class<?>[0];
		}

		tmodel.fireTableDataChanged();
		setColumnWidths(mySql);
		setPaging();
		if( !(tmodel instanceof PagingModel) ) {
			// a paged result says this with its page number
			messageLabel.setText(result != null && result.limitedTo > 0 ? "Limited to first "+result.limitedTo+" rows" : "");
		}

		final Date date = new Date(System.currentTimeMillis()-start);
		updateRuntime(date,fmt,result);
	}

	private void setColumnWidths(final String mySql) {
		final Runnable apply = new Runnable() {
					@Override
					public void run() {
						try {
							TableColumnModel cm = table.getColumnModel();
							final int sz=tmodel.getColumnCount();

							int [] tmp = prefsHistory.getColWidths(mySql);
							if( tmp != null && tmp.length == sz) {
								for (int idx = 0; idx < sz; idx++) {									
									TableColumn column = cm.getColumn(idx);
									column.setPreferredWidth(tmp[idx]);
									addChangeListener(mySql,tmp,column);
								}
							} else {
								FontMetrics fm = table.getFontMetrics(table.getFont());

								int padding = 10;

								final int [] colWidhs = new int[sz];

								for (int idx = 0; idx < sz; idx++) {
									int minWidth =  fm.stringWidth("X - Y");
									TableColumn column = cm.getColumn(idx);

									Class<?> cls = tmodel.getColumnClass(idx);
									Object label = column.getHeaderValue();
									String str = ""+label;
									int labelWidth = fm.stringWidth(str)+10;
									int width = labelWidth;
									if( tmodel.getRowCount()>0) {
										Object first = tmodel.getValueAt(0, idx);
										// the width of what is shown, not of all the hex
										String val = first instanceof BinaryValue ? ((BinaryValue) first).preview() : ""+first;
										width = Math.max(width,fm.stringWidth(val));
									}

									if(cls.isAssignableFrom(String.class) ) {
										if( width > 300) {
											width = 300;
										}
									} else 	if(cls.isAssignableFrom(Timestamp.class) ) {
										width = 160;
									} else 	if(cls.isAssignableFrom(Time.class) ) {
										width = 85;
									} else if(cls.isAssignableFrom(Date.class) || cls.isAssignableFrom(java.sql.Date.class)) {
										width = 80; 
									} 
									colWidhs[idx] = (int) (padding+Math.max(width, minWidth));
									column.setPreferredWidth(colWidhs[idx]);
									prefsHistory.setWidths(mySql, colWidhs);
									addChangeListener(mySql, colWidhs, column);									
								}
							}	
						} catch (Exception e) {
						}
					}

					private void addChangeListener(String mySql, int[] colWidths, TableColumn column) {

						column.addPropertyChangeListener(new PropertyChangeListener() {

							@Override
							public void propertyChange(PropertyChangeEvent evt) {
								if(evt.getPropertyName().equals("preferredWidth")) {

									Object src = evt.getSource();
									if (src instanceof TableColumn) {
										TableColumn tc = (TableColumn) src;
										int idx = tc.getModelIndex();
										int pw = (int)evt.getNewValue();												
										colWidths[idx] = (int)pw;
										prefsHistory.setWidths(mySql, colWidths);
										StringBuilder buf = new StringBuilder();
										for (int i = 0; i < colWidths.length; i++) {
											buf.append(","+colWidths[i]);
										}																				
										prefsHistory.save();
									} 
								}										
							}
						});						
					}
		};

		// wait (bounded) for the column model to be updated to the new structure
		if( table.getColumnModel().getColumnCount() == tmodel.getColumnCount() ) {
			SwingUtilities.invokeLater(apply);
			return;
		}
		final long deadline = System.currentTimeMillis()+5000;
		final javax.swing.Timer wait = new javax.swing.Timer(20, null);
		wait.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if( table.getColumnModel().getColumnCount() == tmodel.getColumnCount() ) {
					wait.stop();
					apply.run();
				} else if( System.currentTimeMillis() > deadline ) {
					wait.stop();
				}
			}
		});
		wait.start();
	}

	protected void setPaging() {


		int pageCount = 0;
		if (tmodel instanceof PagingModel) {
			pageCount = ((PagingModel)tmodel).getPageCount();
		}

		if(scrollable && pageCount>1) {
			btnPageUp.setVisible(true);
			btnPageDown.setVisible(true);
			btnPageToEnd.setVisible(true);
			btnPageToStart.setVisible(true);
			gotoButton.setVisible(true);
			int pg = ((PagingModel)tmodel).getPageOffset()+1;

			if(  pg < pageCount) {
				btnPageDown.setForeground(Look.pageArrow(true));
				btnPageToEnd.setForeground(Look.pageArrow(true));
				btnPageDown.setEnabled(true);
				btnPageToEnd.setEnabled(true);

			} else {
				btnPageDown.setForeground(Look.pageArrow(false));
				btnPageToEnd.setForeground(Look.pageArrow(false));
				btnPageDown.setEnabled(false);
				btnPageToEnd.setEnabled(false);
			}
			if(  pg > 1) {
				btnPageUp.setForeground(Look.pageArrow(true));
				btnPageToStart.setForeground(Look.pageArrow(true));
				btnPageUp.setEnabled(true);
				btnPageToStart.setEnabled(true);
			} else {
				btnPageUp.setForeground(Look.pageArrow(false));
				btnPageToStart.setForeground(Look.pageArrow(false));
				btnPageUp.setEnabled(false);
				btnPageToStart.setEnabled(false);
			}
		} else {
			btnPageUp.setVisible(false);
			btnPageDown.setVisible(false);
			btnPageToEnd.setVisible(false);
			btnPageToStart.setVisible(false);
			gotoButton.setVisible(false);
		}

	}

	protected void updateRuntime(Date date, SimpleDateFormat fmt, Executor exe) {
		jdbcParameterPanel.setRuntime(fmt.format(date));
		tmodel.fireTableStructureChanged();
		table.revalidate();
		table.repaint();
		if( exe != null && exe.error != null ) {
			logError(exe.error, "Error executing SQL");
		}
	}


	private void updateTitle() {
		String db = con == null ? "":con.getName();

		if( file != null ) {
			String nm = db+": "+file.getAbsolutePath();
			if(!hasChanged()) {
				setTitle(nm);
			} else {
				setTitle("* "+nm);
			}
		} else if( dir != null ) {
			if( !hasChanged()) {
				setTitle(db+": "+"New Sql       ("+dir.getAbsolutePath()+")");
			} else {
				setTitle("* "+db+": "+"New Sql       ("+dir.getAbsolutePath()+")");
			}
		}

	}

	private boolean hasChanged() {
		return !originalText.equals(sqlEditorPane.getText())
				|| !originalSettings.equals(settingsText());
	}

	/** hasChanged(), counting a value that is still being typed in a table. */
	private boolean hasUnsavedEdits() {
		jdbcParameterPanel.getJdbcParameterController().stopEditing();
		jdbcParameterPanel.getJdbcMacroController().stopEditing();
		return hasChanged();
	}

	/** What a SQL file holds besides the SQL. */
	private String settingsText() {
		return jdbcParameterPanel.getJdbcParameterController().asText()
				+ MACRO_INDICATOR + "\n"
				+ jdbcParameterPanel.getJdbcMacroController().asText();
	}



	private void docreateAutoCompleteInBackgroung() {
		if( SwingUtilities.isEventDispatchThread() ) {
			Background.run(new Runnable() {

				@Override
				public void run() {
					createAutoComplete();
				}
			});
		} else {
			createAutoComplete();
		}
	}

	private void createAutoComplete()  {
		if(autoComplete != null ) {
			autoComplete.uninstall();
		}

		DefaultCompletionProvider provider = new DefaultCompletionProvider(){
			@Override
			protected boolean isValidChar(char ch) {
				return Character.isLetterOrDigit(ch) || ch=='_'  || ch=='.' || ch=='#';
			}
		};

		provider.addCompletion(new ShorthandCompletion(provider,"case","case when () ... else ... end"));
		provider.addCompletion(new ShorthandCompletion(provider,"select","select * \nfrom "));
		autoCompleteTables.clear();


		JarFileProfile c = con;
		try {
			c = getConnection();
		} catch (SQLException e1) {
			LOG.log(System.Logger.Level.WARNING, e1.toString(), e1);
		}
		String tmp = prefsx.get(c.getName()+PREF_AUTO_COMPLETE, null);
		if( tmp != null ) {
			DatabaseMetaData md = null;
			try {
				md = c.getMetaData();
			} catch (SQLException e1) {
				LOG.log(System.Logger.Level.WARNING, e1.toString(), e1);
			}
			//Database db = new Database(md);
			Map<String,String> added = new HashMap<>();

			String [] p = tmp.split("[,]");
			for (String str : p) {
				if( !added.containsKey(str)) {
					added.put(str,str);
					autoCompleteTables.add(str);
					provider.addCompletion(new BasicCompletion(provider,str));
					String nm []  = str.split("[.]");
					if( nm.length == 1 || nm.length == 2 ) {
						// one part: a table of a database without schemas
						if( nm.length == 2 && !added.containsKey(nm[0])) {
							added.put(nm[0],nm[0]);
							provider.addCompletion(new BasicCompletion(provider,nm[0]));
						}


						ResultSet rs = null;
						try {
							rs = md.getColumns(null, nm.length == 2 ? nm[0] : null, nm[nm.length-1], null);
							if( rs != null && rs.next()) {
								do {
									String name = str+"."+rs.getString("COLUMN_NAME");
									if( !added.containsKey(name)) {
										added.put(name,name);
										provider.addCompletion(new BasicCompletion(provider,name));
									}
								} while(rs.next());
							}
						} catch (SQLException e) {
							LOG.log(System.Logger.Level.WARNING, e.toString(), e);
						} finally {
							if( rs != null ) {
								try {
									rs.close();
								} catch (Exception e) {
								}
							}
						}
					}
				}
			}
		}

		/*
		 String template =  "for (int ${i} = 0; ${i} < ${array}.length; ${i}++) {\n\t${cursor}\n}";
		 Completion tc = new TemplateCompletion(provider, "for", "for-loop", template);
		 provider.addCompletion(tc);
		 */

		//  add velocity macros
		for(LibraryPanel l : libraries) {
			for(us.bringardner.parley.sql.library.Macro m : l.getLibrary().getMacros()) {
				if( m.isValid()) {
					// String template =  "for (int ${i} = 0; ${i} < ${array}.length; ${i}++) {\n\t${cursor}\n}";
					// Completion tc = new TemplateCompletion(this, "for", "for-loop", template)
					String desc = m.getDescription();
					if( desc == null ) {
						desc = "";
					}
					//provider.addCompletion(new TemplateCompletion(provider,"1","#"+m.getName(),"3","short","long"));
					//provider.addCompletion(new ShorthandCompletion(provider,"#"+m.getName(),m.getAutoComplete()));
					provider.addCompletion(new ShorthandCompletion(provider,"#"+m.getName(),m.getAutoComplete(),desc,"long"));
				}
			}
		}

		autoComplete = new AutoCompletion(provider); 
		if( SwingUtilities.isEventDispatchThread() ) {
			autoComplete.install(sqlEditorPane);
		} else {
			SwingUtilities.invokeLater(new Runnable() {
				@Override
				public void run() {
					autoComplete.install(sqlEditorPane);					
				}
			});
		}
	}

	protected boolean highlightMatching(char start,char end, int pos, int inc,Document doc,boolean select)  {
		boolean ret = false;
		int cnt = 1;
		int len= doc.getLength();
		int startPos = pos;
		try {
			while( pos >=0 && pos < len) {
				char c = doc.getText(pos, 1).charAt(0);
				if( c == start) {
					cnt++;
				} else if( c == end) {
					if( --cnt == 0 ) {
						sqlEditorPane.setCaretPosition(pos);
						if( select ) {
							sqlEditorPane.select(startPos, pos);
						}
						return true;
					}
				}
				pos+=inc;
			}
		} catch(BadLocationException e) {

		}
		return ret;
	}

	enum FType {currency,percent,date,datetime,time};
}
