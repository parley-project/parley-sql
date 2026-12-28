package us.bringardner.parley.sql.database;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

public class TableMutableTreeNode  implements MutableTreeNode {

	private static final System.Logger LOG = System.getLogger(TableMutableTreeNode.class.getName());


	private SchemaMutableTreeNode parent;
	private Table table;
	private List<TreeNode> cols;
	

	public TableMutableTreeNode(SchemaMutableTreeNode parent,Table table) {
		this.parent = parent;
		this.table = table;
		
	}



	public Table getTable() {
		return table;
	}



	public List<TreeNode> getCols() {
		return cols;
	}



	@Override
	public TreeNode getChildAt(int childIndex) {
		if( cols == null ) {
			try {
				init();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
		}
		//System.out.println("childIndex="+childIndex);
		return cols.get(childIndex);
	}

	@Override
	public int getChildCount() {
		if( cols == null ) {
			try {
				init();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
		}
		return cols.size();
	}
	
	public void refresh() throws SQLException {
		cols = null;
		table.refresh();
		init();
	}

	private synchronized void init() throws SQLException {
		if( cols == null ) {
		
			List<Column> list = table.getColumns();
			List<TreeNode>tmp = new ArrayList<>();
			for (Column c : list) {
				tmp.add(new ColumnMutableTreeNode(this,c));
			}
			cols = tmp;
			
			List<Index> list2 = table.getIndexes();
			if( list2 != null && list2.size()>0) {
				ListMutableTreeNode node = new ListMutableTreeNode(this, "Indexes", null);
				
				for(Index idx : table.getIndexes()) {
					node.add(new IndexMutableTreeNode(this,idx));
				}
				cols.add(0,node);
			}

		
		}

	}


	@Override
	public TreeNode getParent() {
		return parent;
	}

	@Override
	public int getIndex(TreeNode node) {
		if( cols == null ) {
			try {
				init();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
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
			try {
				init();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			}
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
		return table.getName();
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
