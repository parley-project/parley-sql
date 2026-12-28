package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FullFormatSQLTest {

	@Test
	public void clausesGoOnTheirOwnLines() {
		assertEquals("SELECT\n  a,\n  b\nFROM\n  t\nWHERE\n  c = 1\n  AND d = 2",
				FullFormatSQL.format("SELECT a, b FROM t WHERE c = 1 AND d = 2"));
	}

	@Test
	public void variablesParametersAndCastsAreNotSplit() {
		assertEquals("select\n  a::int,\n  N'x'\nfrom\n  ${schema}.t\nwhere\n  id = $id\n  and n = :name",
				FullFormatSQL.format("select a::int, N'x' from ${schema}.t where id=$id and n=:name"));
	}

	@Test
	public void sqlWithMacrosOnlyHasBracketsIndented() {
		for(String sql : new String[] {
				"#if($x)\nselect 1\n#else\nselect 2\n#end",
				"select #cols(\"a\") from a",
				"#macro(cols $p)\n$p.id\n#end\nselect 1" }) {
			assertEquals(FormatSQL.format(sql), FullFormatSQL.format(sql));
		}
	}

	@Test
	public void onlyWhiteSpaceChanges() {
		for(String sql : new String[] {
				"select `a b`, \"c\", 'it''s (', 'café 日本', x<>1, y>=2, -1, 1.5e-3, j->>'$.a', @v:=1, ? from s.t",
				"select * from a left join b on a.id=b.id where x in (select y from z) -- note\nand 1=1 # hi\n;select 2;",
				"select [my col] from [dbo].[t] where a#=1",
				"## comment\nselect * from ##tmp join #t2 on 1=1",
				"select q'[it's]' from dual", "select '(unterminated", "select /* (\n) */ 1",
				"select 1 --no space\n, 2", "x=-1", "a ! = b", "" }) {
			String once = FullFormatSQL.format(sql);
			assertEquals(sql.replaceAll("\\s", ""), once.replaceAll("\\s", ""));
			assertEquals(once, FullFormatSQL.format(once));
		}
	}

	@Test
	public void randomTextOnlyHasWhiteSpaceChanged() {
		String[] parts = {"select", "from", "where", "and", "a", "1", " ", "\n", "(", ")", ",", ";", ".", "=",
				"<", ">", "-", "/", "*", "'", "\"", "`", "[", "]", "$", "{", "}", ":", "#", "@", "N", "!", "|"};
		java.util.Random random = new java.util.Random(1);
		for(int test = 0; test < 20000; test++ ) {
			StringBuilder sql = new StringBuilder();
			for(int cnt = random.nextInt(20); cnt > 0; cnt-- ) {
				sql.append(parts[random.nextInt(parts.length)]);
			}
			String ret = FullFormatSQL.format(sql.toString());
			assertEquals(sql.toString(), sql.toString().replaceAll("\\s", ""), ret.replaceAll("\\s", ""));
		}
	}
}
