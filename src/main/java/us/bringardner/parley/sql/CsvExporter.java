package us.bringardner.parley.sql;

import java.io.PrintStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.IntPredicate;

import javax.swing.table.TableModel;

/**
 * Writes results as CSV.  The first column of a table model is the row number
 * shown on screen, so it is left out.
 */
public class CsvExporter {

	/** A line with the column names. */
	public static void writeHeader(TableModel model, PrintStream out) {
		for(int col=1, cols = model.getColumnCount(); col < cols; col++) {
			if( col > 1 ) {
				out.print(',');
			}
			out.print(Csv.field(model.getColumnName(col)));
		}
		out.println();
	}

	/** The rows the model holds now. */
	public static void writeRows(TableModel model, PrintStream out) {
		for(int row = 0, rows = model.getRowCount(); row < rows; row++ ) {
			for(int col=1, cols = model.getColumnCount(); col < cols; col++) {
				if( col > 1 ) {
					out.print(',');
				}
				out.print(Csv.field(model.getValueAt(row, col)));
			}
			out.println();
		}
	}

	/**
	 * Every row of the result set, starting again from the first.
	 *
	 * @param keepGoing given the number of rows written so far; false stops the export
	 */
	public static void writeAll(ResultSet rs, PrintStream out, IntPredicate keepGoing) throws SQLException {
		rs.beforeFirst();
		int cols = rs.getMetaData().getColumnCount();
		int row = 0;
		while( rs.next()) {
			for (int col = 1; col <= cols; col++) {
				if( col > 1) {
					out.print(',');
				}
				out.print(Csv.field(BinaryValue.of(rs.getObject(col))));
			}
			out.println();
			if( !keepGoing.test(++row)) {
				break;
			}
		}
	}
}
