package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Proxy;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import javax.swing.table.DefaultTableModel;

import org.junit.Test;

public class CsvExporterTest {

	private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

	private PrintStream out() throws UnsupportedEncodingException {
		return new PrintStream(bytes, true, "UTF-8");
	}

	private String written() throws UnsupportedEncodingException {
		return bytes.toString("UTF-8").replace(System.lineSeparator(), "\n");
	}

	private final DefaultTableModel model = new DefaultTableModel(
			new Object[][] { {1, "a,b", null}, {2, "", 5} }, new Object[] {"#", "name", "n"});

	@Test
	public void headerLeavesOutTheRowNumber() throws Exception {
		CsvExporter.writeHeader(model, out());
		assertEquals("name,n\n", written());
	}

	@Test
	public void rowsLeaveOutTheRowNumber() throws Exception {
		CsvExporter.writeRows(model, out());
		assertEquals("\"a,b\",\n\"\",5\n", written());
	}

	@Test
	public void wholeResultSetIsWritten() throws Exception {
		CsvExporter.writeAll(resultSet("x", "y", "z"), out(), row -> true);
		assertEquals("x\ny\nz\n", written());
	}

	@Test
	public void cancellingStopsTheExport() throws Exception {
		CsvExporter.writeAll(resultSet("x", "y", "z"), out(), row -> row < 2);
		assertEquals("x\ny\n", written());
	}

	@Test
	public void emptyResultSetWritesNothing() throws Exception {
		CsvExporter.writeAll(resultSet(), out(), row -> true);
		assertEquals("", written());
	}

	/** A one column result set, without needing a database. */
	private static ResultSet resultSet(String... values) throws SQLException {
		int[] at = {-1};
		ClassLoader loader = CsvExporterTest.class.getClassLoader();
		ResultSetMetaData meta = (ResultSetMetaData) Proxy.newProxyInstance(loader,
				new Class<?>[] {ResultSetMetaData.class}, (p, method, args) -> 1);
		return (ResultSet) Proxy.newProxyInstance(loader, new Class<?>[] {ResultSet.class},
				(p, method, args) -> {
					switch (method.getName()) {
					case "beforeFirst": at[0] = -1; return null;
					case "next": return ++at[0] < values.length;
					case "getMetaData": return meta;
					case "getObject": return values[at[0]];
					default: throw new UnsupportedOperationException(method.getName());
					}
				});
	}
}
