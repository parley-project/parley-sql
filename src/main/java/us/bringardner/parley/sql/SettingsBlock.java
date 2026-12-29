package us.bringardner.parley.sql;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import us.bringardner.parley.json.Json;
import us.bringardner.parley.json.JsonNull;
import us.bringardner.parley.json.JsonString;
import us.bringardner.parley.json.JsonValue;
import us.bringardner.parley.json.PlainJson;

/**
 * The parameters and Replace entries of a saved .sql file: JSON in a comment at
 * the end, so the file is still SQL.
 *
 * <pre>
 * &#47;* parley-sql
 * {"parameters":[
 *   {"type":"Integer","value":42}
 * ],"replace":[
 *   {"find":"SCHEMA","with":"test"}
 * ]}
 * *&#47;
 * </pre>
 */
class SettingsBlock {

	private static final String START = "/* parley-sql";
	private static final String END = "*/";

	/** What was read from a file. */
	static class Saved {
		String sql;
		/** type and value; the value is null for NULL */
		final List<String[]> parameters = new ArrayList<>();
		/** what to find and what to put there */
		final List<String[]> replace = new ArrayList<>();
	}

	private SettingsBlock() {
	}

	/** The block that goes after the SQL and a line break. */
	static String write(JdbcParameterController.Parameter[] parameters, MacroController.SerchAndReplaceMacro[] macros) {
		List<Map<String,Object>> values = new ArrayList<>();
		for (JdbcParameterController.Parameter parameter : parameters) {
			Object value = parameter.getValue();
			// numbers stay numbers; anything else is the text shown, or null
			if( value != null && !(value instanceof Number) ) {
				value = JdbcParameterController.objectToString(parameter.getType(), value);
			}
			values.add(entry("type", parameter.getType().name(), "value", value));
		}
		List<Map<String,Object>> replace = new ArrayList<>();
		for (MacroController.SerchAndReplaceMacro macro : macros) {
			replace.add(entry("find", macro.target, "with", macro.value));
		}
		String json = "{\"parameters\":"+lines(values)+",\"replace\":"+lines(replace)+"}";
		// a value must not end the comment, or open one inside it, which PostgreSQL counts
		json = json.replace("/*", "/\\u002a").replace("*/", "*\\/");
		return START+"\n"+json+"\n"+END+"\n";
	}

	private static Map<String,Object> entry(String name1, Object value1, String name2, Object value2) {
		Map<String,Object> ret = new LinkedHashMap<>();
		ret.put(name1, value1);
		ret.put(name2, value2);
		return ret;
	}

	private static String lines(List<Map<String,Object>> entries) {
		StringBuilder ret = new StringBuilder("[");
		for (int idx = 0; idx < entries.size(); idx++) {
			ret.append(idx == 0 ? "\n  " : ",\n  ").append(PlainJson.write(entries.get(idx)));
		}
		return ret.append(entries.isEmpty() ? "]" : "\n]").toString();
	}

	/**
	 * Takes the block out of the text of a file.
	 *
	 * @return null if there is no block
	 * @throws RuntimeException if there is one that can't be understood
	 */
	static Saved read(String text) {
		// the line break in front of the block was added when it was saved
		int at = text.lastIndexOf("\n"+START);
		if( at < 0 ) {
			return null;
		}
		int from = at+1+START.length();
		// the file may have been given Windows line endings since it was saved
		boolean crlf = text.startsWith("\r\n", from);
		if( !crlf && !text.startsWith("\n", from) ) {
			return null;
		}
		int end = text.indexOf(END, from);
		if( end < 0 ) {
			return null;
		}
		JsonValue json = Json.parse(text.substring(from, end));
		Saved ret = new Saved();
		// anything typed after the block is SQL too
		String after = text.substring(end+END.length());
		ret.sql = text.substring(0, crlf && at > 0 && text.charAt(at-1) == '\r' ? at-1 : at) + (after.isBlank() ? "" : after);
		if( json.getOrAbsent("parameters").isPresent() ) {
			for (JsonValue parameter : json.get("parameters").elements()) {
				String type = parameter.get("type").string();
				// throws if it isn't a type
				JdbcParameterController.DATA_TYPE.valueOf(type);
				JsonValue value = parameter.get("value");
				ret.parameters.add(new String[] {type, value instanceof JsonNull ? null
						: value instanceof JsonString ? value.string() : value.toString()});
			}
		}
		if( json.getOrAbsent("replace").isPresent() ) {
			for (JsonValue entry : json.get("replace").elements()) {
				ret.replace.add(new String[] {entry.get("find").string(), entry.get("with").string()});
			}
		}
		return ret;
	}
}
