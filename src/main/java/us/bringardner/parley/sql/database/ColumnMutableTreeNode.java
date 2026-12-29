package us.bringardner.parley.sql.database;

import java.sql.SQLException;
import java.util.Enumeration;

import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

public class ColumnMutableTreeNode implements MutableTreeNode {

	private static final System.Logger LOG = System.getLogger(ColumnMutableTreeNode.class.getName());

	private Column column;
	private TreeNode parent; 
	
	public ColumnMutableTreeNode(TreeNode parent, Column c) {
		this.parent = parent;
		this.column = c;
		if( c == null ) {
			throw new IllegalArgumentException("Column may not be null");
		}
	}
	
	

	public Column getColumn() {
		return column;
	}



	@Override
	public TreeNode getChildAt(int childIndex) {
		//  no children
		return null;
	}

	@Override
	public int getChildCount() {
		//  no children
		return 0;
	}

	@Override
	public TreeNode getParent() {
		return parent;
	}

	@Override
	public int getIndex(TreeNode node) {
		return -1;
	}

	@Override
	public boolean getAllowsChildren() {
		return false;
	}

	@Override
	public boolean isLeaf() {
		return true;
	}

	@Override
	public Enumeration<? extends TreeNode> children() {
		return new Enumeration<TreeNode>() {

			@Override
			public boolean hasMoreElements() {
				return false;
			}

			@Override
			public TreeNode nextElement() {
				return null;
			}
			
		};
	}
	
	public String toString() {
		if( column.isExpression()) {
			return column.getName();
		}
		String k=null;
		try {
			k = column.isPK() ? " PK" : "";
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			LOG.log(System.Logger.Level.WARNING, e.toString(), e);
		}
		return column.getName()+" ("+column.getTypeName()+")" +k;
	}


	@Override
	public void insert(MutableTreeNode child, int index) {
		throw new IllegalStateException("Not supported");
		
	}


	@Override
	public void remove(int index) {
		throw new IllegalStateException("Not supported");		
	}


	@Override
	public void remove(MutableTreeNode node) {
		throw new IllegalStateException("Not supported");
		
	}


	@Override
	public void setUserObject(Object object) {
		if (object instanceof Column) {
			column =  (Column) object;
		} else {
			throw new IllegalStateException("Not a Column type="+object.getClass());
		}
		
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

}
