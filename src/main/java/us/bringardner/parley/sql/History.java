package us.bringardner.parley.sql;

import us.bringardner.parley.files.FileSource;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class History {

	private static final System.Logger LOG = System.getLogger(History.class.getName());
	private static final char LINE_SEPERATOR = '`';
	private static final char NEW_LINE = '\n';
	public static final char EOT = (char)3;
	// starts a line saved with SavedText: earlier files used a ` for a line break,
	// which also broke any ` in the SQL
	private static final char ESCAPED = (char)2;
	
	static final String HOME = System.getProperty("user.home")+"/.jdbctool";

	private String name="";
	private List<String> history;
	private Map<Integer,int []> widths;
	
	private int maxHistory=200;
	

	public int getMaxHistory() {
		return maxHistory;
	}



	public void setMaxHistory(int maxHistory) {
		this.maxHistory = maxHistory;
	}



	public History(String name) {
		this.name = name;
		load();
	}


	
	
	public int size() {
		return history.size();
	}
	
	public List<String> getHistory() {
		return history;
	}
	
	public void setWidths(String sql, int [] colWidths) {
		widths.put(sql.hashCode(), colWidths);		
	}
	
	public int [] getColWidths(String sql) {
		int [] ret = widths.get(sql.hashCode());
		return ret;
	}
	
	private synchronized void load() {
		
		List<String> tmp = new ArrayList<>();
		Map<Integer,int []> tmpWidths = new HashMap<>();
		
		{
			Scanner in =  null;
			try {
				FileSource f = FileSource.of(HOME, name);
				int mx = -1;
				if( f.exists() && f.length() > 0 ) {
					in = new Scanner(f.getInputStream());
				}
				while(in != null && in.hasNextLine()) {
					String line = in.nextLine();
					if( mx < 0 ) {
						mx = Integer.parseInt(line);
						maxHistory = mx;
					} else {
						if( line.length() > 0 && line.charAt(0) == ESCAPED ) {
							line = SavedText.unescape(line.substring(1));
						} else {
							line = line.replace(LINE_SEPERATOR, NEW_LINE);
						}
						int eot = line.indexOf(History.EOT);
						if( eot >= 0 ) {
							String str = line.substring(eot+1);
							if( str.charAt(0) == EOT ) {
								// the widths start at 1 because of the extra EOT
								line = line.substring(0,eot);
								int[] colWidths = parseWidths(str.substring(1)); 
								tmpWidths.put(line.hashCode(), colWidths);
							}
						}
						tmp.add(line);
					}
				}
			} catch (Exception e) {
			} finally {
				if( in != null ) {
					try {
						in.close();
					} catch (Exception e2) {
					}
				}
			}
		}
		history = tmp;
		widths = tmpWidths;

	}

	
	private int[] parseWidths(String str) {
		
		String parts[] = str.split("[,]");
		int [] ret = new int[parts.length];
		for (int idx = 0; idx < ret.length; idx++) {
			ret[idx] = Integer.parseInt(parts[idx], 16);
		}
		
		return ret;
	}



	private String append(String sql,int[] colWidths) {
		StringBuilder buf = new StringBuilder();
		for (int idx = 0; idx < colWidths.length; idx++) {
			if( idx > 0 ) {
				buf.append(',');
			}
			buf.append(Integer.toHexString(colWidths[idx]));			
		}

		//  two EOT to identify new format
		return sql+EOT+EOT+buf;
	}
	

	public synchronized void save() {
		PrintWriter out = null;
		try {
			FileSource home = FileSource.of(HOME);
			if( !home.exists()) {
				home.mkdirs();
			}
			out = new PrintWriter(home.getChild(name).getOutputStream());
			out.println(""+maxHistory);
			for(String val : history) {
				int [] colWidths = widths.get(val.hashCode()); 
				val = ESCAPED + SavedText.escape(val.replace('\r', ' '));
				
				if( colWidths !=null && colWidths.length>0) {
					val = append(val, colWidths);
				}
				out.println(val);
			}			
		} catch (IOException e) {
			LOG.log(System.Logger.Level.WARNING, e.toString(), e);
		} finally {
			if( out != null ) {
				try {
					out.close();
				} catch (Exception e2) {
				}
			}
		}
	}

	
	

	public void clearAll() {
		history.clear();
		widths.clear();
	}



	public void addOrUpdate(String mySql) {
		int idx = history.indexOf(mySql);
		if( idx >= 0  ) {
			history.remove(idx);
			//widths.remove(tmp.hashCode());
		} 
		history.add(0, mySql);
		while(history.size()>maxHistory) {
			history.remove(maxHistory);
			//widths.remove(tmp.hashCode());
		}
		
	}
	

}
