package us.bringardner.parley.sql.database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

import us.bringardner.parley.sql.config.JarFileProfile;

public class DatabaseMutableTreeNode  implements MutableTreeNode {

	// replaced, never changed, so the screen can read it while it is being read again
	private volatile List<SchemaMutableTreeNode> dbs = new ArrayList<>();
	private String name;

	public DatabaseMutableTreeNode(String name, JarFileProfile md) throws SQLException {
		super();
		this.name = name;
		initDatabase(md);
	}

	/** With nothing under it until {@link #refresh} reads the database. */
	public DatabaseMutableTreeNode(String name) {
		this.name = name;
	}

	public String toString() {
		return name;
	}

	private void initDatabase(JarFileProfile md) throws SQLException {
		List<SchemaMutableTreeNode> found = new ArrayList<>();
		ResultSet rs = md.getMetaData().getSchemas();
		if ( rs != null ) {
			if( rs.next()) {
				do {
					Schema schema = new Schema(rs.getString(1),false, md);
					found.add(new SchemaMutableTreeNode(this,schema));
				} while(rs.next());
			}else {
				rs = md.getMetaData(). getCatalogs();
				if ( rs != null ) {
					if( rs.next()) {
						do {
							Schema schema = new Schema(rs.getString(1),true, md);
							found.add(new SchemaMutableTreeNode(this,schema));
						} while(rs.next());
					}
				}	
			}
		} 
		if( found.isEmpty()) {
			// SQLite has neither schemas nor catalogs: list its tables together
			found.add(new SchemaMutableTreeNode(this, new Schema("", false, md)));
		}
		dbs = found;
	}


	@Override
	public int getChildCount() {
		return dbs.size();
	}

	@Override
	public TreeNode getParent() {
		//  null?  OR this?
		return null;
	}

	@Override
	public int getIndex(TreeNode node) {
		return dbs.indexOf(node);
	}

	@Override
	public boolean getAllowsChildren() {
		return true;
	}

	@Override
	public boolean isLeaf() {
		return false;
	}

	@Override
	public Enumeration<TreeNode> children() {
		return new Enumeration<TreeNode>() {
			int pos = 0;

			@Override
			public boolean hasMoreElements() {
				return pos < dbs.size();
			}

			@Override
			public TreeNode nextElement() {
				return dbs.get(pos++);
			}
		};
	}

	public void refresh(JarFileProfile md) throws SQLException {
		initDatabase(md);
	}

	@Override
	public void insert(MutableTreeNode child, int index) {
		// TODO Auto-generated method stub
		throw new IllegalStateException("Not supported");
	}

	@Override
	public void remove(int index) {
		// TODO Auto-generated method stub
		throw new IllegalStateException("Not supported");
	}

	@Override
	public void remove(MutableTreeNode node) {
		// TODO Auto-generated method stub
		throw new IllegalStateException("Not supported");
	}

	@Override
	public void setUserObject(Object object) {
		// TODO Auto-generated method stub
		throw new IllegalStateException("Not supported");
	}

	@Override
	public void removeFromParent() {
		// TODO Auto-generated method stub
		throw new IllegalStateException("Not supported");
	}

	@Override
	public void setParent(MutableTreeNode newParent) {
		// TODO Auto-generated method stub
		throw new IllegalStateException("Not supported");
	}

	@Override
	public TreeNode getChildAt(int childIndex) {
		return dbs.get(childIndex);
	}



}
