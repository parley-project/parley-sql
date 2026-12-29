package us.bringardner.parley.sql.database;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Names as they have to be written in SQL: quoted when the database needs it, else as they are. */
public class SqlNames {

	private static final Pattern PLAIN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

	/** words of the SQL standard that are often used as names; a driver lists only its others */
	private static final String RESERVED = "all,alter,and,any,array,as,asc,between,both,by,case,cast,check,"
			+ "collate,column,constraint,create,cross,current,default,delete,desc,distinct,drop,else,end,"
			+ "except,exists,false,fetch,filter,for,foreign,from,full,grant,group,having,in,inner,insert,"
			+ "intersect,interval,into,is,join,lateral,leading,left,like,limit,natural,not,null,offset,on,"
			+ "only,or,order,outer,over,partition,primary,range,references,right,row,rows,select,session,"
			+ "set,some,table,then,to,trailing,true,union,unique,update,user,using,value,values,when,where,"
			+ "window,with";

	private final String quote;
	private final boolean lowerCase;
	private final boolean upperCase;
	private final Set<String> reserved = new HashSet<>(Arrays.asList(RESERVED.split(",")));

	public SqlNames(DatabaseMetaData md) throws SQLException {
		String mark = md.getIdentifierQuoteString();
		// a space means the database can't quote
		quote = mark == null ? "" : mark.trim();
		lowerCase = md.storesLowerCaseIdentifiers();
		upperCase = md.storesUpperCaseIdentifiers();
		String more = md.getSQLKeywords();
		if( more != null ) {
			for (String word : more.split(",")) {
				reserved.add(word.trim().toLowerCase(Locale.ROOT));
			}
		}
	}

	public String name(String name) {
		if( quote.isEmpty() || (PLAIN.matcher(name).matches()
				&& !reserved.contains(name.toLowerCase(Locale.ROOT))
				// unquoted, the database would change the case and not find it
				&& !(lowerCase && !name.equals(name.toLowerCase(Locale.ROOT)))
				&& !(upperCase && !name.equals(name.toUpperCase(Locale.ROOT))))) {
			return name;
		}
		return quote+name.replace(quote, quote+quote)+quote;
	}

	/** The table with its schema or catalog, if it has one. */
	public String table(Table table) {
		String schema = table.getSchema().getName();
		return schema.isEmpty() ? name(table.getName()) : name(schema)+"."+name(table.getName());
	}

	/** The column with its table; an expression as it is. */
	public String column(Column column) {
		return column.isExpression() ? column.getName() : table(column.getTable())+"."+name(column.getName());
	}
}
