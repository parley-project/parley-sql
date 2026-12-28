package us.bringardner.parley.sql.database;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

public class IndexMutableTreeNode  implements MutableTreeNode {

	
	private TableMutableTreeNode parent;
	private List<ColumnMutableTreeNode> cols;
	private Index index;
	 
	
	public IndexMutableTreeNode(TableMutableTreeNode parent,Index index) {
		this.parent = parent;
		this.index = index;
	}

	
	public List<ColumnMutableTreeNode> getCols() {
		return cols;
	}



	@Override
	public TreeNode getChildAt(int childIndex) {
		if( cols == null ) {
			init();
		}
		//System.out.println("childIndex="+childIndex);
		return cols.get(childIndex);
	}

	@Override
	public int getChildCount() {
		if( cols == null ) {
			init();
		}
		return cols.size();
	}

	public void refresh() {
		cols = null;
		init();
	}
	
	private synchronized void init() {
		if( cols == null ) {
			List<Column> list = index.getColumns();
			List<ColumnMutableTreeNode>tmp = new ArrayList<>();
			for (Column c : list) {
				tmp.add(new ColumnMutableTreeNode(this,c));
			}
			cols = tmp;
		}
		
	}


	@Override
	public TreeNode getParent() {
		return parent;
	}

	@Override
	public int getIndex(TreeNode node) {
		if( cols == null ) {
			init();
		}
		int ret = cols.indexOf(node);
		return ret;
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
		if( cols == null ) {
			init();
		}
		return new Enumeration<TreeNode>() {
			int pos = 0;
			
			@Override
			public boolean hasMoreElements() {
				return pos < cols.size();
			}

			@Override
			public TreeNode nextElement() {
				return cols.get(pos++);
			}
		};
	}

	public String toString() {
		return index.toString();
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
	
}
