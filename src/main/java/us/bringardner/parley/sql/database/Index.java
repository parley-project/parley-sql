package us.bringardner.parley.sql.database;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Index {
	public enum Direction{ASC,DESC};
	
	private String name;
	private Direction direction;
	private Table table;
	private List<Column> columns = new ArrayList<>();
	private boolean unique;
	
	public String toString() {
		return name+" ("+direction+", unique="+unique+")";
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Direction getDirection() {
		return direction;
	}
	public void setDirection(Direction direction) {
		this.direction = direction;
	}
	public Table getTable() {
		return table;
	}
	public void setTable(Table table) {
		this.table = table;
	}
	public List<Column> getColumns() {
		return columns;
	}
	public void setColumns(List<Column> columns) {
		this.columns = columns;
	}
	public boolean isUnique() {
		return unique;
	}
	public void setUnique(boolean unique) {
		this.unique = unique;
	}
	
	public void addColumn(int pos,String colName) throws SQLException {
		Column c = table.getColumn(colName);
		if( c != null ) {
			columns.add(pos-1,c);
		}
	}
	
	
}
