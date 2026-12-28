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
	
	public Library () {
		
	}
	
	public Library (String name) {
		this.name = name;
	}

	public Library(String name,String data) {
		this(name);
		// split after the #end that closes each macro, not after those inside it
		int from = 0;
		for(int[] end = Macro.findEnd(data, from); end != null; end = Macro.findEnd(data, from)) {
			macros.add(new Macro(data.substring(from, end[1]).trim()));
			from = end[1];
		}
		String rest = data.substring(from).trim();
		if( !rest.isEmpty()) {
			macros.add(new Macro(rest+"#end"));
		}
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
			String nm = macro.getName();
			if( nm != null ) {
				nm = nm.trim();
				if( !nm.isEmpty()) {
					ret.append(macro.toString());
					ret.append("\n");
				}
			}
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
