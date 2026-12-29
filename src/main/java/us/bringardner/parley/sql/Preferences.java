package us.bringardner.parley.sql;

import us.bringardner.parley.files.FileSource;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;

public class Preferences {

	private static final System.Logger LOG = System.getLogger(Preferences.class.getName());
	public static interface UpdateListener {
		public void update(String key, String value);
	}
	
	private List<UpdateListener> liseners = new ArrayList<>();
	// starts a value saved with SavedText
	private static final char ESCAPED = (char)2;
	private static final char LINE_SEPERATOR = '`';
	private static final char NEW_LINE = '\n';
	private static Map<String,Preferences> instances = new HashMap<>();
	private static final String HOME = System.getProperty("user.home")+"/.jdbctool";

	private String name="";
	private Map<String,String> preferences;

	public Preferences(String name) {
		this.name = name;
		load();
	}


	public synchronized Set<String> getKeys() {
		return preferences.keySet();
	}
	
	
	public void addListener(UpdateListener l ) {
		liseners.add(l);	
	}
	
	public void removeListener(UpdateListener l) {
		liseners.remove(l);
	}

	public static synchronized Preferences userNodeForPackage(Class<?> class1) {
		return userNodeForPackage(class1.getName());
	}

	public static synchronized Preferences userNodeForPackage(String name) {
		Preferences ret = instances.get(name);
		if( ret == null ) {
			ret = new Preferences(name);
			instances.put(name, ret);
		}
		return ret;
	}

	public void clearStartsWith(String prefix) {
		List<String> rem = new ArrayList<>();
		for(String name : preferences.keySet()) {
			if( name.startsWith(prefix)) {
				rem.add(name);
			}
		}
		for (String name : rem) {
			preferences.remove(name);
		}
	}

	public String get(String key, String def) {
		if( preferences == null ) {
			load();
		}

		String ret = preferences.get(key);
		if( ret == null ) {
			ret = def;
		}
		
		return ret;
	}

	private synchronized void load() {
		if( preferences == null ) {
			Map<String,String> tmp = new TreeMap<>();
			{
				Scanner in =  null;
				try {
					FileSource f = FileSource.of(HOME, getFileName());
					if( !f.exists()) {
						// settings saved when the app was JdbcTool; the next write uses the new name
						f = FileSource.of(HOME, oldName(getFileName()));
					}
					if( f.exists() && f.length() > 0 ) {
						in = new Scanner(f.getInputStream());
					}
					while(in != null && in.hasNextLine()) {
						String line = in.nextLine();
						int idx= line.indexOf('=');
						if( idx > 0 ) {
							String key = line.substring(0, idx);
							String val = line.substring(idx+1);
							if( !"null".equals(val) ) {
								tmp.put(key, decode(val));
							}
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
			preferences = tmp;			
		}
	}

	/**
	 * A value as it is written. Only one that needs it is escaped, so the others
	 * read the same in an earlier version.
	 */
	static String encode(String value) {
		value = value.replace('\r', ' ');
		if( value.indexOf(NEW_LINE) < 0 && value.indexOf(LINE_SEPERATOR) < 0 ) {
			return value;
		}
		return ESCAPED + SavedText.escape(value);
	}

	/** Earlier files used a ` for a line break. */
	static String decode(String value) {
		if( value.length() > 0 && value.charAt(0) == ESCAPED ) {
			return SavedText.unescape(value.substring(1));
		}
		return value.replace(LINE_SEPERATOR, NEW_LINE);
	}

	/** The file name the same settings had when the app was JdbcTool. */
	static String oldName(String name) {
		return name.replace("us.bringardner.parley.sql.ParleySqlApplication", "com.jdbctool.JdbcToolApplication")
				.replace("us.bringardner.parley.sql.", "com.jdbctool.");
	}

	private String getFileName() {
		return name;
	}

	public void put(String name, String value) {
		if( value == null ) {
			preferences.remove(name);
		} else {
			preferences.put(name, value);
		}
		for (UpdateListener l : liseners) {
			l.update(name, value);
		}
	}

	public synchronized void write() {
		PrintWriter out = null;
		try {
			FileSource home = FileSource.of(HOME);
			if( !home.exists()) {
				home.mkdirs();
			}
			out = new PrintWriter(home.getChild(getFileName()).getOutputStream());
			for(String ke : preferences.keySet()) {
				String val = preferences.get(ke);
				out.println(ke+"="+encode(val));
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

	public int size() {
		return preferences.size();
	}

	public boolean containsKey(String key) {
		return preferences.containsKey(key);
	}
	
	public boolean containsValue(String val) {
		return preferences.containsValue(val);
	}


	public void clearAll() {
		preferences.clear();
	}
	
	/*
	public void put(String key, List<String> list) {
		clearStartsWith(key);
		for(int idx=0,sz=list.size(); idx<sz; idx++) {
			put(key+idx,list.get(idx));
		}
	}
	*/

}
