package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayDeque;
import java.util.Queue;

import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;

import org.junit.Test;

public class TreeLoaderTest {

	/** A tree with one node under the top that has to be read before it opens. */
	private static class Fixture {
		final DefaultMutableTreeNode top = new DefaultMutableTreeNode("top");
		final DefaultMutableTreeNode slow = new DefaultMutableTreeNode("slow");
		final Queue<Runnable> waiting = new ArrayDeque<>();
		final TreePath path = new TreePath(new Object[] {top, slow});
		JTree tree;
		TreeLoader loader;
		int reads;

		Fixture(boolean fails) throws Exception {
			slow.setAllowsChildren(true);
			top.add(slow);
			SwingUtilities.invokeAndWait(() -> {
				tree = new JTree(new javax.swing.tree.DefaultTreeModel(top, true));
				loader = new TreeLoader(tree, waiting::add,
						node -> node == slow && slow.getChildCount() == 0,
						node -> () -> {
							reads++;
							if( fails ) {
								throw new IllegalStateException("no database");
							}
							slow.add(new DefaultMutableTreeNode("child", false));
						});
				tree.addTreeWillExpandListener(loader);
			});
		}

		/** Does the waiting reads, then what they left for the screen thread. */
		void finish() throws Exception {
			while( !waiting.isEmpty() ) {
				waiting.remove().run();
			}
			SwingUtilities.invokeAndWait(() -> { });
		}

		void expand() throws Exception {
			SwingUtilities.invokeAndWait(() -> tree.expandPath(path));
		}
	}

	@Test
	public void opensOnceRead() throws Exception {
		Fixture f = new Fixture(false);
		f.expand();
		f.expand();
		assertFalse(f.tree.isExpanded(f.path));
		assertTrue(f.loader.isLoading(f.slow));
		assertEquals(1, f.waiting.size());
		f.finish();
		assertTrue(f.tree.isExpanded(f.path));
		assertFalse(f.loader.isLoading(f.slow));
		assertEquals(1, f.reads);
	}

	@Test
	public void staysClosedIfReadingFails() throws Exception {
		Fixture f = new Fixture(true);
		f.expand();
		f.finish();
		assertFalse(f.tree.isExpanded(f.path));
		assertFalse(f.loader.isLoading(f.slow));
		assertTrue(f.waiting.isEmpty());
	}
}
