package us.bringardner.parley.sql;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shared daemon threads for short background work, so queries, page loads, history saves and
 * the like reuse idle threads instead of creating a new thread each time.
 */
public final class Background {

	private static ThreadFactory factory(final String prefix) {
		final AtomicInteger count = new AtomicInteger();
		return new ThreadFactory() {
			@Override
			public Thread newThread(Runnable r) {
				Thread t = new Thread(r, prefix+"-"+count.incrementAndGet());
				t.setDaemon(true);
				return t;
			}
		};
	}

	/** General work; idle threads are reused and reclaimed after 60 seconds. */
	private static final ExecutorService POOL = Executors.newCachedThreadPool(factory("parley-sql-worker"));
	/** Work that touches a shared ResultSet cursor and so must not run concurrently. */
	private static final ExecutorService SERIAL = Executors.newSingleThreadExecutor(factory("parley-sql-serial"));

	private Background() {
	}

	public static void run(Runnable task) {
		POOL.execute(task);
	}

	/** Runs tasks one at a time, in submission order. */
	public static void runSerial(Runnable task) {
		SERIAL.execute(task);
	}
}
