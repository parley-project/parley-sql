package us.bringardner.parley.sql;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Predicate;

import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.tree.ExpandVetoException;
import javax.swing.tree.TreePath;

/**
 * Reads a tree node's children away from the screen thread, so that a slow
 * database doesn't freeze the window. A node that hasn't been read stays closed
 * until it has, then opens. Its methods are for the screen thread.
 */
class TreeLoader implements TreeWillExpandListener {

	/** Reads from the database; runs on the loader's executor. */
	interface Work {
		void run() throws Exception;
	}

	private static final System.Logger LOG = System.getLogger(TreeLoader.class.getName());

	private final JTree tree;
	private final Executor executor;
	private final Predicate<Object> needsLoad;
	private final java.util.function.Function<Object, Work> loader;
	private final Set<Object> loading = Collections.newSetFromMap(new IdentityHashMap<>());

	/**
	 * @param needsLoad whether a node's children are still to be read
	 * @param loader what reads them
	 */
	TreeLoader(JTree tree, Executor executor, Predicate<Object> needsLoad,
			java.util.function.Function<Object, Work> loader) {
		this.tree = tree;
		this.executor = executor;
		this.needsLoad = needsLoad;
		this.loader = loader;
	}

	boolean isLoading(Object node) {
		return loading.contains(node);
	}

	@Override
	public void treeWillExpand(TreeExpansionEvent event) throws ExpandVetoException {
		TreePath path = event.getPath();
		Object node = path.getLastPathComponent();
		if( isLoading(node) ) {
			throw new ExpandVetoException(event);
		}
		if( needsLoad.test(node) ) {
			load(path, loader.apply(node), () -> {
				// still not read if that failed: leave it closed
				if( !needsLoad.test(node) ) {
					tree.expandPath(path);
				}
			});
			throw new ExpandVetoException(event);
		}
	}

	@Override
	public void treeWillCollapse(TreeExpansionEvent event) {
	}

	/**
	 * Does the work on the executor and then runs done on the screen thread,
	 * whether or not the work failed. Nothing happens if the node is already busy.
	 */
	void load(TreePath path, Work work, Runnable done) {
		Object node = path.getLastPathComponent();
		if( !loading.add(node) ) {
			return;
		}
		tree.repaint();
		executor.execute(() -> {
			try {
				work.run();
			} catch (Exception e) {
				LOG.log(System.Logger.Level.WARNING, e.toString(), e);
			} finally {
				SwingUtilities.invokeLater(() -> {
					loading.remove(node);
					tree.repaint();
					done.run();
				});
			}
		});
	}
}
