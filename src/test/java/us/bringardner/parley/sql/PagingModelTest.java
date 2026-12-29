package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JTable;

import org.junit.Test;

public class PagingModelTest {

	/** An empty result that records whether it and its statement were closed. */
	private static class Result {
		boolean closed;
		boolean statementClosed;
		final Statement statement = fake(Statement.class, name -> {
			statementClosed |= name.equals("close");
			return null;
		});
		final ResultSet rs = fake(ResultSet.class, name -> {
			closed |= name.equals("close");
			return name.equals("last") ? Boolean.FALSE : name.equals("getStatement") ? statement : null;
		});

		private static <T> T fake(Class<T> type, java.util.function.Function<String,Object> answer) {
			return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
					(proxy, method, args) -> answer.apply(method.getName())));
		}

		boolean isOpen() {
			return !closed && !statementClosed;
		}
	}

	private static PagingModel model() {
		PagingModel model = new PagingModel();
		model.createPagingScrollPaneForTable(new JTable(model), null);
		return model;
	}

	@Test
	public void theStatementIsClosedWhenItsResultIsReplaced() throws SQLException {
		PagingModel model = model();
		Result first = new Result();
		Result second = new Result();
		model.setResultSet(first.rs, null);
		assertTrue(first.isOpen());
		model.setResultSet(second.rs, null);
		assertTrue(first.closed && first.statementClosed);
		assertTrue(second.isOpen());
		model.setUpdateCount(1);
		assertTrue(second.closed && second.statementClosed);
	}

	@Test
	public void aPageSizeBelowOneIsIgnored() throws SQLException {
		PagingModel model = model();
		int size = model.getPageSize();
		model.setPageSize(0);
		model.setPageSize(-5);
		assertEquals(size, model.getPageSize());
		model.setResultSet(new Result().rs, null);
		model.close();
	}

	@Test
	public void closeClosesBoth() throws SQLException {
		PagingModel model = model();
		Result result = new Result();
		model.setResultSet(result.rs, null);
		model.close();
		assertFalse(result.isOpen());
		assertTrue(result.closed && result.statementClosed);
		model.close();
	}
}
