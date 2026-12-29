package us.bringardner.parley.sql.database;

import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A CREATE TABLE statement for a table as the database describes it. */
public class CreateTable {

	/** drivers give a huge size to a type that was declared without one */
	private static final int NO_LIMIT = 1_000_000;
	private static final int MOST_DIGITS = 1000;

	private CreateTable() {
	}

	public static String of(Table table, SqlNames names) throws SQLException {
		List<String> lines = new ArrayList<>();
		List<Column> key = table.getPrimaryKey();
		for (Column col : table.getColumns()) {
			StringBuilder line = new StringBuilder(names.name(col.getName()));
			line.append(' ').append(col.getTypeName()).append(size(col));
			if( col.isPK() || !col.isNullable()) {
				line.append(" NOT NULL");
			}
			if( col.isPK() && key.size() == 1 ) {
				line.append(" PRIMARY KEY");
			}
			lines.add(line.toString());
		}
		// a key of several columns is declared once, for the table
		if( key.size() > 1 ) {
			List<String> parts = new ArrayList<>();
			for (Column col : key) {
				parts.add(names.name(col.getName()));
			}
			lines.add("PRIMARY KEY ("+String.join(", ", parts)+")");
		}
		return "CREATE TABLE "+names.name(table.getName())+" (\n\t"+String.join(",\n\t", lines)+"\n)\n";
	}

	/** The length, or precision and scale, for the types that are declared with one. */
	static String size(Column col) {
		int size = col.getSize();
		String typeName = col.getTypeName();
		// a name such as VARCHAR(20) has it already
		if( size <= 0 || typeName.indexOf('(') >= 0 ) {
			return "";
		}
		if( col.getType() == Types.DECIMAL || col.getType() == Types.NUMERIC ) {
			if( size > MOST_DIGITS ) {
				return "";
			}
			return col.getPrecision() > 0 ? "("+size+","+col.getPrecision()+")" : "("+size+")";
		}
		// by name, since text types are reported as VARCHAR and take no length
		String name = typeName.toLowerCase(Locale.ROOT);
		boolean sized = name.contains("char") || name.equals("binary") || name.equals("varbinary")
				|| name.equals("binary varying");
		return sized && size < NO_LIMIT ? "("+size+")" : "";
	}
}
