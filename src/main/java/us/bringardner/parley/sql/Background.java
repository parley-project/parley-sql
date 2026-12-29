package us.bringardner.parley.sql;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

import us.bringardner.parley.core.NamedExecutors;

/**
 * Shared daemon threads for short background work, so queries, page loads, history saves and
 * the like reuse idle threads instead of creating a new thread each time.
 */
public final class Background {

	/** General work; idle threads are reused and reclaimed after 60 seconds. */
	private static final ExecutorService POOL = NamedExecutors.cached("parley-sql-worker");
	/** Work that touches a shared ResultSet cursor and so must not run concurrently. */
	private static final ExecutorService SERIAL = NamedExecutors.singleThread("parley-sql-serial");

	/** Reading the database tree, so a slow server doesn't hold up the screen. */
	private static final ExecutorService METADATA = NamedExecutors.singleThread("parley-sql-metadata");

	private Background() {
	}

	public static void run(Runnable task) {
		POOL.execute(task);
	}

	/** The executor for reading database metadata, one request at a time. */
	static Executor metadata() {
		return METADATA;
	}

	/** Runs tasks one at a time, in submission order. */
	public static void runSerial(Runnable task) {
		SERIAL.execute(task);
	}
}
