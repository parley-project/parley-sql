package us.bringardner.parley.sql.database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import us.bringardner.parley.sql.config.JarFileProfile;

public class Database  {
	private List<Schema> schemas = new ArrayList<Schema>();

	public Database(JarFileProfile md) throws SQLException {
		ResultSet rs = md.getMetaData().getSchemas();
		try {
			if( rs.next()) {
				do {
					Schema schema = new Schema(rs.getString(1),false, md);
					schemas.add(schema);
				} while(rs.next());

			}
			if( schemas.size() == 0) {
				rs.close();
				rs = md.getMetaData().getCatalogs();
				if( rs.next()) {

					do {
						Schema schema = new Schema(rs.getString(1),true, md);
						schemas.add(schema);
					} while(rs.next());
				}
			}
		} finally {
			try {
				rs.close();
			} catch (Exception e) {
			}
		}
	}



	public List<Schema> getSchemas() {
		return schemas;
	}



	public String toString() {
		return "Database";
	}


}
