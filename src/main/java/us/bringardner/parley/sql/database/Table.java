package us.bringardner.parley.sql.database;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Table {

	private static final System.Logger LOG = System.getLogger(Table.class.getName());
	private String name;
	private String tableType;
	private Schema schema;
	private List<Column> columns;
	private List<Column> primaryKey;
	private List<Index> indexes;



	public Table(String name, Schema schema, String type) {
		this.name = name;
		this.schema = schema;
		this.tableType = type;
	}

	public String getName() {
		return name;
	}
	public Schema getSchema() {
		return schema;
	}

	public String getFullName() {
		return schema.getName().isEmpty() ? name : schema.getName()+"."+name;
	}


	public String getTableType() {
		return tableType;
	}

	public List<Column> getPrimaryKey() throws SQLException {
		if( primaryKey == null ) {
			synchronized (this) {
				if( primaryKey == null ) {
					// by position in the key; the driver gives them by name
					Map<Integer,Column> tmp = new TreeMap<>();
					DatabaseMetaData md = schema.getProfile().getMetaData();
					ResultSet rs=null;
					try {
						rs = md.getPrimaryKeys(schema.catalogFilter(), schema.schemaFilter(), name);
						if( rs.next() ) {
							do {
								/*

    TABLE_CAT String => table catalog (may be null)
    TABLE_SCHEM String => table schema (may be null)
    TABLE_NAME String => table name
    COLUMN_NAME String => column name
    KEY_SEQ short => sequence number within primary key( a value of 1 represents the first column of the primary key, a value of 2 would represent the second column within the primary key).
    PK_NAME String => primary key name (may be null) 								
								 */
								String name = rs.getString("COLUMN_NAME");
								Column c = getColumn(name);
								if( c != null ) {
									tmp.put(rs.getInt("KEY_SEQ"), c);
								}
								
							} while(rs.next());
						}

					} catch (Exception e) {
						// TODO: handle exception
					} finally {
						if( rs != null ) {
							try {
								rs.close();
							} catch (Exception e2) {
							}
						}
					}
					primaryKey = new ArrayList<>(tmp.values());
				}
			}
		}
		return primaryKey;
	}

	/** Whether what SQL is written from, the columns and the key, has been read. */
	public boolean isRead() {
		return columns != null && primaryKey != null;
	}

	public void refresh() {
		// the key and the indexes hold the old columns, so they go too
		columns = null;
		primaryKey = null;
		indexes = null;
	}
	
	public List<Column> getColumns() throws SQLException {
		if( columns == null) {
			synchronized (this) {
				if( columns == null) {
					//  set cursor
					List<Column> tmp = new ArrayList<Column>();
					DatabaseMetaData md = schema.getProfile().getMetaData();
					ResultSet rs;
					try {
						//System.out.println("schema="+schema.getName()+" table="+name);
						rs = md.getColumns(schema.catalogFilter(), schema.schemaFilter(), name, null);
						if( rs.next() ) {
							do {
								/*
								 * 
COLUMN_NAME String => column name
DATA_TYPE int => SQL type from java.sql.Types
TYPE_NAME String => Data source dependent type name, for a UDT the type name is fully qualified
NULLABLE int => is NULL allowed.

    columnNoNulls - might not allow NULL values
    columnNullable - definitely allows NULL values
    columnNullableUnknown - nullability unknown 

ORDINAL_POSITION int => index of column in table (starting at 1)


 								TABLE_CAT String => table catalog (may be null)
TABLE_SCHEM String => table schema (may be null)
TABLE_NAME String => table name
COLUMN_NAME String => column name
DATA_TYPE int => SQL type from java.sql.Types
TYPE_NAME String => Data source dependent type name, for a UDT the type name is fully qualified
COLUMN_SIZE int => column size.
BUFFER_LENGTH is not used.
DECIMAL_DIGITS int => the number of fractional digits. Null is returned for data types where DECIMAL_DIGITS is not applicable.
NUM_PREC_RADIX int => Radix (typically either 10 or 2)
NULLABLE int => is NULL allowed.

    columnNoNulls - might not allow NULL values
    columnNullable - definitely allows NULL values
    columnNullableUnknown - nullability unknown 

REMARKS String => comment describing column (may be null)
COLUMN_DEF String => default value for the column, which should be interpreted as a string when the value is enclosed in single quotes (may be null)
SQL_DATA_TYPE int => unused
SQL_DATETIME_SUB int => unused
CHAR_OCTET_LENGTH int => for char types the maximum number of bytes in the column
ORDINAL_POSITION int => index of column in table (starting at 1)
IS_NULLABLE String => ISO rules are used to determine the nullability for a column.

    YES --- if the column can include NULLs
    NO --- if the column cannot include NULLs
    empty string --- if the nullability for the column is unknown 


								 */
								//String sh = rs.getString("TABLE_SCHEM");
								//String cat = rs.getString("TABLE_CAT");
								// _ in a name is a wildcard here, so other tables can match
								if( !isThisTable(rs)) {
									continue;
								}
								String name = rs.getString("COLUMN_NAME");
								//System.out.println("sh="+sh+" table="+this.name+" table="+name+" cat="+cat);
								
								
								int type = rs.getInt("DATA_TYPE");
								String typeName = rs.getString("TYPE_NAME");
								int pos = rs.getInt("ORDINAL_POSITION");
								int size = rs.getInt("COLUMN_SIZE");
								int prec = rs.getInt("DECIMAL_DIGITS");
								String tmp2  = rs.getString("IS_NULLABLE");
								boolean nullable = tmp2.equals("YES");
								tmp.add(new Column(this,name,type,typeName,pos,nullable,size,prec));
							} while(rs.next());
						}
						columns = tmp;
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						LOG.log(System.Logger.Level.WARNING, e.toString(), e);
					}
					//  reset cursor
				}
			}
		}
		return columns;
	}


	public List<Index> getIndexes() throws SQLException {
		if( indexes == null) {
			synchronized (this) {
				if( indexes == null) {
					DatabaseMetaData md = schema.getProfile().getMetaData();
					ResultSet rs;
					try {
						rs = md.getIndexInfo(schema.catalogFilter(), schema.schemaFilter(), name, false, false);
						Map<String,Index> tmp = new TreeMap<>();
						if( rs.next() ) {
							do {
								/*

    TABLE_CAT String => table catalog (may be null)
    TABLE_SCHEM String => table schema (may be null)
    TABLE_NAME String => table name
    NON_UNIQUE boolean => Can index values be non-unique. false when TYPE is tableIndexStatistic
    INDEX_QUALIFIER String => index catalog (may be null); null when TYPE is tableIndexStatistic
    INDEX_NAME String => index name; null when TYPE is tableIndexStatistic
    TYPE short => index type:
        tableIndexStatistic - this identifies table statistics that are returned in conjuction with a table's index descriptions
        tableIndexClustered - this is a clustered index
        tableIndexHashed - this is a hashed index
        tableIndexOther - this is some other style of index 
    ORDINAL_POSITION short => column sequence number within index; zero when TYPE is tableIndexStatistic
    COLUMN_NAME String => column name; null when TYPE is tableIndexStatistic
    ASC_OR_DESC String => column sort sequence, "A" => ascending, "D" => descending, may be null if sort sequence is not supported; null when TYPE is tableIndexStatistic
    CARDINALITY int => When TYPE is tableIndexStatistic, then this is the number of rows in the table; otherwise, it is the number of unique values in the index.
    PAGES int => When TYPE is tableIndexStatisic then this is the number of pages used for the table, otherwise it is the number of pages used for the current index.
    FILTER_CONDITION String => Filter condition, if any. (may be null) 
								 */
								String name = rs.getString("INDEX_NAME");
								if( name != null ) {
									String colName = rs.getString("COLUMN_NAME");
									if( colName != null ) {
										String dir = rs.getString("ASC_OR_DESC");
										if( dir == null ) {
											dir = "ASC";
										}
										int pos = rs.getInt("ORDINAL_POSITION");
										if ( pos >=0 ) {
											boolean non_unique = rs.getBoolean("NON_UNIQUE");
											Index idx = tmp.get(name);
											if( idx == null ) {
												idx = new Index();
												idx.setName(name);
												idx.setTable(this);
												idx.setUnique(!non_unique);
												idx.setDirection(dir.toLowerCase().startsWith("a") ? Index.Direction.ASC:Index.Direction.DESC);
												tmp.put(name, idx);
											}
											idx.addColumn(pos,colName);
										}
									}
								}
							} while(rs.next());

						}
						List<Index> tmpList = new ArrayList<>();
						for(Index idx: tmp.values()) {
							tmpList.add(idx);
						}
						indexes = tmpList;
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						//e.printStackTrace();
					}

				}
			}
		}

		return indexes;
	}

	private boolean isThisTable(ResultSet rs) throws SQLException {
		String wanted = schema.schemaFilter();
		return name.equals(rs.getString("TABLE_NAME"))
				&& (wanted == null || wanted.equals(rs.getString("TABLE_SCHEM")));
	}

	public Column getColumn(String colName) throws SQLException {
		List<Column> cols = getColumns();
		for (Column c : cols) {
			if( c.getName().equals(colName)) {
				return c;
			}
		}

		return null;
	}




}
