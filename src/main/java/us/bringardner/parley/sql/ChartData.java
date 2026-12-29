package us.bringardner.parley.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * The columns and rows of a query result, to draw a chart from.  It is read from a result that
 * can be read again, or collected from the rows as the table takes them, for drivers that can
 * only read a result once.
 * <p>
 * Columns are numbered from 1, as in JDBC, so a row's element 0 isn't used.
 */
class ChartData {

	private final String[] labels;
	private final String[] names;
	private final String[] typeNames;
	private final int[] types;
	private final List<Object[]> rows = new ArrayList<>();

	ChartData(String[] labels, String[] names, int[] types, String[] typeNames) {
		this.labels = labels;
		this.names = names;
		this.types = types;
		this.typeNames = typeNames;
	}

	/** The columns of a result, with no rows yet. */
	static ChartData columnsOf(ResultSetMetaData md) throws SQLException {
		int count = md.getColumnCount();
		ChartData ret = new ChartData(new String[count], new String[count], new int[count], new String[count]);
		for (int col = 1; col <= count; col++) {
			ret.labels[col-1] = md.getColumnLabel(col);
			ret.names[col-1] = md.getColumnName(col);
			ret.types[col-1] = md.getColumnType(col);
			ret.typeNames[col-1] = md.getColumnTypeName(col);
		}
		return ret;
	}

	/** Every row of a result that can be read again. */
	static ChartData read(ResultSet rs) throws SQLException {
		ChartData ret = columnsOf(rs.getMetaData());
		rs.beforeFirst();
		while (rs.next()) {
			Object[] row = new Object[ret.getColumnCount()+1];
			for (int col = 1; col < row.length; col++) {
				switch (ret.getType(col)) {
				case Types.DATE: row[col] = rs.getDate(col); break;
				case Types.TIME:
				case Types.TIME_WITH_TIMEZONE: row[col] = rs.getTime(col); break;
				case Types.TIMESTAMP:
				case Types.TIMESTAMP_WITH_TIMEZONE: row[col] = rs.getTimestamp(col); break;
				default: row[col] = rs.getObject(col);
				}
			}
			ret.add(row);
		}
		return ret;
	}

	/** Adds a row: the value of column 1 is in element 1. */
	void add(Object[] row) {
		rows.add(row);
	}

	List<Object[]> getRows() {
		return rows;
	}

	int getColumnCount() {
		return labels.length;
	}

	/** The column's name in the result: the one given with "as", if there was one. */
	String getLabel(int col) {
		String label = labels[col-1];
		return label == null || label.isBlank() ? names[col-1] : label;
	}

	/** The number of the column with this label or name, or -1 if there is none. */
	int find(String name) {
		for (int col = 1; col <= getColumnCount(); col++) {
			if( name.equals(getLabel(col))) {
				return col;
			}
		}
		for (int col = 1; col <= getColumnCount(); col++) {
			if( name.equals(names[col-1])) {
				return col;
			}
		}
		return -1;
	}

	int getType(int col) {
		return types[col-1];
	}

	String getTypeName(int col) {
		return typeNames[col-1];
	}

	/** False if the row has no value (NULL) in the column, so there is nothing to plot. */
	boolean hasValue(Object[] row, int col) {
		return row[col] != null;
	}

	/** A row's value as a number to plot; dates and times are milliseconds. */
	double getNumber(Object[] row, int col) throws SQLException {
		Object value = row[col];
		int type = getType(col);
		boolean time = type == Types.DATE || type == Types.TIME || type == Types.TIMESTAMP
				|| type == Types.TIME_WITH_TIMEZONE || type == Types.TIMESTAMP_WITH_TIMEZONE;
		if( value instanceof Number ) {
			return ((Number) value).doubleValue();
		}
		if( value instanceof Boolean ) {
			return ((Boolean) value) ? 1 : 0;
		}
		if( value instanceof java.util.Date ) {
			return ((java.util.Date) value).getTime();
		}
		if( value == null ) {
			throw new SQLException("Column "+getLabel(col)+" has a row with no value.");
		}
		String text = value.toString().trim();
		try {
			if( time ) {
				// some drivers give dates and times as text
				if( type == Types.DATE ) {
					return java.sql.Date.valueOf(text).getTime();
				}
				if( type == Types.TIME || type == Types.TIME_WITH_TIMEZONE ) {
					return java.sql.Time.valueOf(text).getTime();
				}
				return java.sql.Timestamp.valueOf(text).getTime();
			}
			return Double.parseDouble(text);
		} catch (IllegalArgumentException e) {
			throw new SQLException("Column "+getLabel(col)+" is not a number: "+text, e);
		}
	}
}
