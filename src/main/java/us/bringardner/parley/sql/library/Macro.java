package us.bringardner.parley.sql.library;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class represents an Apache Velocity macro.
 * In this context a macro is a named set of SQL that can be referenced in Parley SQL and expanded into SQL.
 * The objective is to reuse complicated logic.
 * 
 * @author E015887
 *
 */
public class Macro {
	//## This is a comment.**
	private static final String COMMENT_START = "##";
	private static final String COMMENT_END   = "**";
	
	// Velocity comments and escapes (skipped), what opens a block (group 1), and #end (group 2)
	private static final Pattern BLOCKS = Pattern.compile(
			"#\\*(?s:.*?)\\*#|##[^\n]*|\\\\#\\{?\\w+\\}?"
			+ "|#\\{?(macro|if|foreach|define)\\}?\\s*\\(|#\\{?(end)\\}?");

	private String name;
	private String value;
	private String description;
	private String author; 
	private String textAbove = "";
	private List<String> parameters = new ArrayList<>();
	
	public Macro() {
		
	}
	
	public Macro(String text) {
		int start = start(text);
		if( start < 0 ) {
			throw new IllegalArgumentException("text does not have a maro");
		}
		// the description is above the macro; ## and ** inside it are SQL
		String above = text.substring(0, start);
		int from = above.indexOf(COMMENT_START);
		int to = above.lastIndexOf(COMMENT_END);
		if( from >= 0 && to >= from+COMMENT_START.length() ) {
			description = above.substring(from+COMMENT_START.length(), to);
		}
		
		int[] close = findEnd(text, start);
		if( close == null ) {
			throw new IllegalArgumentException("text does not have a maro");
		}
		//  crop the #macro and #end from the text.
		text = text.substring(start+6, close[0]); 
		
		start = text.indexOf('(');
		if( start < 0 ) {
			throw new IllegalArgumentException("text does not have a maro");
		}
		int end = text.indexOf(')');
		if( end < 0 ) {
			throw new IllegalArgumentException("text does not have a maro");
		}
		//  get the name and parameters
		String tmp = text.substring(start+1, end).trim();
		String [] parts = tmp.split("\\s");
		name = parts[0];
		for(int idx=1; idx < parts.length; idx++ ) {
			addParameter(parts[idx].replace('$', ' ').trim());
		}
		
		value = text.substring(end+1);
	}
	
	/** Where the first #macro( that isn't commented out starts, or -1. */
	static int start(String text) {
		Matcher m = BLOCKS.matcher(text);
		while( m.find() ) {
			if( "macro".equals(m.group(1)) ) {
				return m.start();
			}
		}
		return -1;
	}

	/**
	 * Finds the #end that closes the first block at or after from, stepping over the
	 * blocks inside it.  Returns where that #end starts and where it stops, or null.
	 */
	static int[] findEnd(String text, int from) {
		Matcher m = BLOCKS.matcher(text);
		int depth = 0;
		boolean found = m.find(from);
		while( found ) {
			if( m.group(1) != null ) {
				depth++;
			} else if( m.group(2) != null && --depth <= 0 ) {
				return new int[] {m.start(), m.end()};
			}
			found = m.find();
		}
		return null;
	}

	public boolean isValid() {
		return (name != null && value != null && !name.trim().isEmpty() && !value.trim().isEmpty());
	}
	
	public String toString() {
		StringBuilder ret = new StringBuilder();
		if( description != null && !description.isEmpty()) {
			ret.append(COMMENT_START+description+COMMENT_END+"\n");
		}
		
		ret.append("#macro( "+name);
		for (String p : parameters) {
			if(p != null && p.trim().length()>0) {
				ret.append(" $"+p);
			}
		}
		
		ret.append(" )");
		if( value != null ) {
			ret.append(value);
		}
		ret.append("#end");
		
		return ret.toString();
	}
	public List<String> getParameters() {
		return parameters;
	}
	public void setParameters(List<String> parameters) {
		this.parameters = parameters;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	/** What a library file has above the macro, apart from its description. */
	public String getTextAbove() {
		return textAbove;
	}
	void setTextAbove(String textAbove) {
		this.textAbove = textAbove;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	
	public void addParameter(String param) {
		parameters.add(param);
	}
	
	public boolean removeParameter(String param) {
		return parameters.remove(param);
	}
	
	public String getAutoComplete() {
		StringBuilder ret = new StringBuilder("#"+name+"(");
		for(int idx=0,sz=parameters.size(); idx < sz; idx++ ) {
			if( idx > 0 ) {
				ret.append(" '"+parameters.get(idx).trim()+"'");
			} else {
				//  first one
				ret.append("'"+parameters.get(idx).trim()+"'");
			}
			
		}
		ret.append(")");
		return ret.toString();
	}
	
	
	public static void main(String args[] ) {
			Macro m = new Macro( COMMENT_START+" this is a COMPLICATED PIEAC OF CODE"+COMMENT_END+"\n"+
					"#macro( cnt_loose_notes $cus_table $table )case when (${cus_table}.tag_loose_coin='Y') then 0 else (((${table}.f1+n1)+(${table}.f2+n2)/2+(${table}.f5+n5)/5+(${table}.f10+n10)/10+(${table}.f20+n20)/20+(${table}.f50+n50)/50+(${table}.f100+n100)/100))-\r\n" + 
					"		(((TRUNC(${table}.f1/100)+TRUNC(${table}.n1/100)+TRUNC(${table}.f2/200)+TRUNC(${table}.n2/200)+TRUNC(${table}.f5/500)+TRUNC(${table}.n5/500)+\r\n" + 
					"		TRUNC(${table}.f10/1000)+TRUNC(${table}.n10/1000)+TRUNC(${table}.f20/2000)+TRUNC(${table}.n20/2000)+TRUNC(${table}.f50/5000)+TRUNC(${table}.n50/5000)+\r\n" + 
					"		TRUNC(${table}.f100/10000)+TRUNC(${table}.n100/10000)))*100) end #end\r\n" + 
					"");
			
			System.out.println("name="+m.getName());
			System.out.println("desc='"+m.getDescription()+"'");
			System.out.println("p.size="+m.getParameters().size());
			System.out.println("val='"+m.getValue()+"'");
			System.out.println(m.toString());
	}

	
	
}
