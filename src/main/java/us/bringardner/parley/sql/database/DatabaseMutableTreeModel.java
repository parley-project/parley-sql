package us.bringardner.parley.sql.database;

import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;

public class DatabaseMutableTreeModel extends DefaultTreeModel {
	private static final long serialVersionUID = 1L;

	public DatabaseMutableTreeModel(TreeNode root, boolean asksAllowsChildren) {
		super(root, asksAllowsChildren);
	}

	

}
