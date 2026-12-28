package us.bringardner.parley.sql.database;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

public class ListMutableTreeNode implements MutableTreeNode {

	
	private String name;
	private List<TreeNode> kids;
	private TreeNode parent;

	public ListMutableTreeNode(TreeNode parent,String name, List<TreeNode> nodes) {
		this.parent = parent;
		this.name = name;
		this.kids = nodes;
		if( kids == null ) {
			kids = new ArrayList<TreeNode>();
		}
	}
	
	
	public String toString() {
		return name;
	}
	
	@Override
	public TreeNode getChildAt(int childIndex) {
		return kids.get(childIndex);
	}

	@Override
	public int getChildCount() {
		return kids.size();
	}

	@Override
	public TreeNode getParent() {
		return parent;
	}

	@Override
	public int getIndex(TreeNode node) {
		return kids.indexOf(node);
	}

	@Override
	public boolean getAllowsChildren() {
		return true;
	}

	@Override
	public boolean isLeaf() {
		return getChildCount() == 0;
	}

	@Override
	public Enumeration<TreeNode> children() {
		return new Enumeration<TreeNode>() {
			int pos = 0;
			
			@Override
			public boolean hasMoreElements() {
				return pos < kids.size();
			}

			@Override
			public TreeNode nextElement() {
				return kids.get(pos++);
			}
		};
	}

	public void add(MutableTreeNode child) {
		kids.add(child);
	}
	
	@Override
	public void insert(MutableTreeNode child, int index) {
		kids.add(index, child);
	}

	@Override
	public void remove(int index) {
		kids.remove(index);
	}

	@Override
	public void remove(MutableTreeNode node) {
		kids.remove(node);
	}

	@Override
	public void setUserObject(Object object) {
		name =  object.toString();
	}

	@Override
	public void removeFromParent() {
		if (parent instanceof MutableTreeNode) {
			((MutableTreeNode) parent).remove(this);
		}
	}

	@Override
	public void setParent(MutableTreeNode newParent) {
		parent = newParent;
	}

}
