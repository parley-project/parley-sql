package us.bringardner.parley.sql;

import us.bringardner.parley.files.FileSource;

import java.io.IOException;
import java.util.Stack;

public class FormatSQL {

	public static void main(String[] args) throws IOException {

		FileSource file = FileSource.of("I:\\Workspace\\Issues\\ADJUSTMENT NOTIFICATION SENT\\Adjustment Notification Sent02.sql");	

		String sql = ParleySqlApplication.readFile(file);
		//sql = "rpad(LTRIM(RTRIM(Adjustments.Name)),30,' ') as Name";

		/*
		sql ="SELECT Adjustments.Type, rpad(LTRIM(RTRIM(Adjustments.Name)),30,' ') as Name,\r\n" + 
				" 	case when(Adjustments.Address1 is null) then '                              ' else rpad(LTRIM(RTRIM(Adjustments.Address1)),30,' ') end as Address1,\r\n" + 
				" 	case when(Adjustments.Address2 is null) then '                              ' else rpad(LTRIM(RTRIM(Adjustments.Address2)),30,' ') end as Address2,\r\n" + 
				"";

		sql = "FROM (1\n" + 
					
				"(2 (2.1)\n" + 
				"(3\n" + 
				"\n" + 
				"(4\n" + 
				"4)3)2)1)"
				;
*/
		//System.out.println(sql);
		System.out.println("--------------");
		String sql2 = format(sql);
		System.out.println(sql2);
	}

	/**
	 * Indents what is inside brackets that span more than one line.  Indentation outside
	 * them is left alone.  Formatting the result again changes nothing.
	 */
	public static String format(String sql) {
		StringBuilder ret = new StringBuilder();
		// work on characters, not bytes, so that non-ASCII text isn't garbled
		char [] data = sql.toCharArray();
		// brackets and line breaks inside quotes and comments don't count
		char [] code = hideQuotesAndComments(data);
		// for each open bracket: does it span more than one line?
		Stack<Boolean> stack = new Stack<>();
		int tabs=0;
		for (int idx = 0; idx < data.length; idx++) {
			switch (code[idx]) {
			case '(':
				ret.append('(');
				//  is the close on the same line
				int end = findMatch('(', ')',idx+1,code);
				int nl = findNext('\n',idx+1,code);
				boolean spansLines = nl >= 0 && nl < end;
				stack.push(spansLines);
				if( spansLines ) {
					newLine(ret, ++tabs);
					// drop the white space that was there
					idx = skip(data, idx+1, " \t\r\n") - 1;
				}
				break;
			case ')':
				// an empty stack means one ')' too many: keep it as it is
				if( stack.isEmpty() || !stack.pop()) {
					ret.append(')');
					break;
				}
				// the ')' goes on a line of its own
				while( Character.isWhitespace(ret.charAt(ret.length()-1))) {
					ret.setLength(ret.length()-1);
				}
				newLine(ret, --tabs);
				ret.append(')');
				// and whatever follows it starts a new line
				int next = skip(data, idx+1, " \t\r");
				if( next < data.length && data[next] != '\n') {
					newLine(ret, tabs);
					idx = next - 1;
				}
				break;
			case '\n':
				ret.append('\n');
				if( tabs > 0 ) {
					indent(ret, tabs);
					idx = skip(data, idx+1, " \t") - 1;
				}
				break;
			default:
				ret.append(data[idx]);
				break;
			}
		}
		return ret.toString();
	}

	private static void newLine(StringBuilder str, int tabs) {
		str.append('\n');
		indent(str, tabs);
	}

	private static void indent(StringBuilder str, int tabs) {
		for(int cnt=0; cnt < tabs; cnt++ ) {
			str.append('\t');
		}
	}

	/** The index of the first character, from idx on, that is not one of these. */
	private static int skip(char[] data, int idx, String these) {
		while( idx < data.length && these.indexOf(data[idx]) >= 0 ) {
			idx++;
		}
		return idx;
	}

	/**
	 * A copy of the sql with everything inside quotes and comments replaced,
	 * so that it can't be taken for a bracket or a line break.
	 */
	private static char[] hideQuotesAndComments(char[] data) {
		char [] ret = data.clone();
		int idx = 0;
		while( idx < data.length ) {
			char ch = data[idx];
			char next = idx+1 < data.length ? data[idx+1] : 0;
			int end = idx+1;
			if( ch == '\'' || ch == '"' || ch == '`') {
				// a doubled quote ends one quoted part and starts the next
				while( end < data.length && data[end] != ch ) {
					end += data[end] == '\\' && ch != '`' ? 2 : 1;
				}
				end++;
			} else if( ch == '#' || (ch == '-' && next == '-')) {
				// to the end of the line, but not the line break itself
				while( end < data.length && data[end] != '\n') {
					end++;
				}
			} else if( ch == '/' && next == '*') {
				end++;
				while( end < data.length && !(data[end] == '/' && data[end-1] == '*' && end > idx+2)) {
					end++;
				}
				end++;
			} else {
				idx++;
				continue;
			}
			end = Math.min(end, data.length);
			for( ; idx < end; idx++ ) {
				ret[idx] = '_';
			}
		}
		return ret;
	}

	private static int findNext(char c, int start, char[] data) {
		int ret = -1;
		for(int idx=start; idx < data.length && ret < 0; idx++ ) {
			if( data[idx] == c) {
				ret = idx;
			}
		}

		return ret;
	}


	private static int findMatch(char open,char close, int idx, char[] data) {
		int ret = -1;
		int cnt = 0;

		while(idx < data.length && ret < 0) {
			if( data[idx] == open) {
				cnt++;
			} else if( data[idx] == close ) {
				if( --cnt < 0 ) {
					ret = idx;
				}
			}
			idx++;
		}

		return ret;
	}



}
