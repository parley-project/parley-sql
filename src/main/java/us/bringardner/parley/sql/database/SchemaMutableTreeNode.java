package us.bringardner.parley.sql.database;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

public class SchemaMutableTreeNode implements MutableTreeNode {

	private static final System.Logger LOG = System.getLogger(SchemaMutableTreeNode.class.getName());

	private Schema schema;
	private DatabaseMutableTreeNode parent;
	private List<TableMutableTreeNode> tables;
	

	public SchemaMutableTreeNode(DatabaseMutableTreeNode parent,Schema schema) {
		this.parent = parent;
		this.schema = schema;
		
	}




	public Schema getSchema() {
		return schema;
	}




	public List<TableMutableTreeNode> getTables() {
		return tables;
	}


	public void refresh() {
		tables = null;
		schema.refresh();
		init();
	}

	@Override
	public TreeNode getChildAt(int childIndex) {
		if( tables == null ) {
			init();
		}
		if( childIndex >= tables.size()) {
			LOG.log(System.Logger.Level.DEBUG, "getChildAt size="+tables.size()+" childIndex="+childIndex);
		}
		//System.out.println("Get table from schema idx="+childIndex);
		return tables.get(childIndex);
	}

	@Override
	public int getChildCount() {
		if( tables == null ) {
			init();
		}
		//System.out.println(schema.getName()+" child count = "+tables.size());
		return tables.size();
	}

	private synchronized void init() {
		if( tables == null ) {

			List<Table> list = schema.getTables();
			ArrayList<TableMutableTreeNode> tmp = new ArrayList<>();
			for (Table table : list) {
				tmp.add(new TableMutableTreeNode(this, table));
			}
			tables = tmp;

		}

	}

	@Override
	public TreeNode getParent() {
		return parent;
	}

	@Override
	public int getIndex(TreeNode node) {
		return tables.indexOf(node);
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
				return pos < tables.size();
			}

			@Override
			public TreeNode nextElement() {
				return tables.get(pos++);
			}
		};
	}

	public String toString() {
		return schema.getName().isEmpty() ? "Tables" : schema.getName();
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





}
