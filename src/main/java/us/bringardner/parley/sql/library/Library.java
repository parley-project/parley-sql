package us.bringardner.parley.sql.library;

import us.bringardner.parley.files.FileSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import us.bringardner.parley.sql.ParleySqlApplication;

/*
 * A library is a set of Macros
 */
public class Library {
	private String name;
	/**
	 * The Library might be global or specific to a JDBC Profile.
	 * Global libraries have a null profileName.
	 */
	private String profileName;
	private List<Macro> macros = new ArrayList<>();
	// comments and anything else after the last macro
	private String textBelow = "";
	
	public Library () {
		
	}
	
	public Library (String name) {
		this.name = name;
	}

	public Library(String name,String data) {
		this(name);
		// split after the #end that closes each macro, not after those inside it
		int from = 0;
		for(int[] end = Macro.findEnd(data, 0); end != null; end = Macro.findEnd(data, end[1])) {
			String text = data.substring(from, end[1]);
			int start = Macro.start(text);
			// a block that isn't in a macro stays with the text around it
			if( start >= 0 ) {
				add(text, start);
				from = end[1];
			}
		}
		String rest = data.substring(from);
		int start = Macro.start(rest);
		if( start >= 0 ) {
			// the #end is missing
			add(rest.stripTrailing()+"#end", start);
		} else {
			textBelow = rest.strip();
		}
	}

	/** Adds the macro that starts at start, keeping what is written above it. */
	private void add(String text, int start) {
		String above = text.substring(0, start);
		String description = "";
		// the ##description** is the one that ends its line, nearest the macro
		int end = above.lastIndexOf("**");
		int from = end < 2 ? -1 : above.lastIndexOf("##", end-2);
		if( from >= 0 ) {
			int newLine = above.indexOf('\n', end);
			if( above.substring(end+2, newLine < 0 ? above.length() : newLine).isBlank()) {
				description = above.substring(from, end+2)+"\n";
				above = above.substring(0, from)+above.substring(end+2);
			}
		}
		Macro macro = new Macro(description+text.substring(start));
		macro.setTextAbove(above.strip());
		macros.add(macro);
	}
	
	

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getProfileName() {
		return profileName;
	}

	public void setProfileName(String profileName) {
		this.profileName = profileName;
	}

	public List<Macro> getMacros() {
		return macros;
	}

	public void setMacros(List<Macro> macros) {
		this.macros = macros;
	}
	
	public void addMacro( Macro macro) {
		macros.add(macro);
	}
	
	public void removeMacro(int idx) {
		macros.remove(idx);
	}
	
	public String toString() {
		StringBuilder ret = new StringBuilder();
		for (Macro macro : macros) {
			if( !macro.getTextAbove().isEmpty()) {
				ret.append(macro.getTextAbove()).append('\n');
			}
			String nm = macro.getName();
			if( nm != null ) {
				nm = nm.trim();
				if( !nm.isEmpty()) {
					ret.append(macro.toString());
					ret.append("\n");
				}
			}
		}
		if( !textBelow.isEmpty()) {
			ret.append(textBelow).append('\n');
		}
		return ret.toString();
	}
	
	
	public static void main(String []args) throws IOException {
		FileSource file = FileSource.of("I:\\Temp\\JdbcTool\\MacroExample.vm");
		String data = ParleySqlApplication.readFile(file);
		
		Library l = new Library(file.getName(),data);
		System.out.println("size="+l.macros.size());
		System.out.println(l.toString());
	}
	
	
}
