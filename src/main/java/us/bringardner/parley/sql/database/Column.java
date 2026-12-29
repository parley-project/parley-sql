package us.bringardner.parley.sql.database;

import java.sql.SQLException;

public class Column {
	private String name;
	private Table table;
	private int type ;
	private String typeName;
	private int pos;
	private Boolean isPK;
	private boolean isNullable;
	private int size;
	private int precision;
	
	public Column(Table table, String name, int type, String typeName,int pos,boolean nullable,int size, int precisions) {
		this.table = table;
		this.name = name;
		this.type = type;
		this.typeName = typeName;
		this.pos = pos;
		this.isNullable = nullable;
		this.size = size;
		this.precision = precisions;
	}
	
	
	
	/** Part of an index that is computed, not a column of the table. */
	public boolean isExpression() {
		return typeName == null;
	}

	public boolean isNullable() {
		return isNullable;
	}



	public int getSize() {
		return size;
	}



	public int getPrecision() {
		return precision;
	}



	public boolean isPK() throws SQLException {
		if( isExpression()) {
			return false;
		}
		if( isPK == null ) {
			isPK = table.getPrimaryKey().contains(this);
		}
		
		return isPK;
	}
	public String getName() {
		return name;
	}
	public Table getTable() {
		return table;
	}
	public int getType() {
		return type;
	}

	public String getTypeName() {
		return typeName;
	}

	public int getPos() {
		return pos;
	}
	
	
	public String getFullName() {
		return table.getFullName()+"."+name;
	}

	
	
	
}
