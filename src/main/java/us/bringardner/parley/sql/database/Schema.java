package us.bringardner.parley.sql.database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import us.bringardner.parley.sql.config.JarFileProfile;

public class Schema {

	private static final System.Logger LOG = System.getLogger(Schema.class.getName());

	private String name;
	private List<Table> tables;
	private JarFileProfile md;
	private boolean isCatalog;


	public Schema(String name, boolean isCatalog , JarFileProfile md) {
		this.name = name;
		this.md = md;
		this.isCatalog = isCatalog;
	}

	
	
	public boolean isCatalog() {
		return isCatalog;
	}

	/** What the metadata calls take as the catalog: null unless this is one. */
	String catalogFilter() {
		return isCatalog ? name : null;
	}

	/**
	 * What the metadata calls take as the schema: null for a catalog, and for a
	 * database that has neither, where the name is empty.
	 */
	String schemaFilter() {
		return isCatalog || name.isEmpty() ? null : name;
	}



	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public void refresh() {
		tables = null;
	}

	public List<Table> getTables() {
		if( tables == null ) {
			synchronized (this) {
				if( tables == null ) {
					ResultSet rs = null;
					List<Table> tmp = new ArrayList<>();
					try {
					LOG.log(System.Logger.Level.DEBUG, "get table "+name+" is catalog="+isCatalog);
					
						rs = md.getMetaData().getTables(catalogFilter(), schemaFilter(), null, null);
						if( rs.next() ) {
							do {
								String nm = rs.getString("TABLE_NAME");
								String type = rs.getString("TABLE_TYPE" );
								tmp.add(new Table(nm,  this,type));
							} while(rs.next());
						}
						tables = tmp;
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						LOG.log(System.Logger.Level.WARNING, e.toString(), e);
					} finally {
						try {
							rs.close();
						} catch (Exception e2) {
						}
					}
				}
			}
		}
		return tables;
	}
	
	JarFileProfile getProfile() {
		return md;
	}


}
