package us.bringardner.parley.sql.library;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LibraryTest {

	private static final String NESTED =
			"#macro( one $t )\n"
			+ "#if( $t )a#{else}b#end\n"
			+ "#foreach( $x in [1,2] )$x#{end}ending\n"
			+ "#end";

	@Test
	public void endInsideAMacroDoesNotSplitIt() {
		Library lib = new Library("l", NESTED + "\n##second**\n#macro( two )x#end\n");
		assertEquals(2, lib.getMacros().size());
		Macro one = lib.getMacros().get(0);
		assertEquals("one", one.getName());
		assertEquals("\n#if( $t )a#{else}b#end\n#foreach( $x in [1,2] )$x#{end}ending\n", one.getValue());
		assertEquals("second", lib.getMacros().get(1).getDescription());
		assertEquals("x", lib.getMacros().get(1).getValue());
	}

	@Test
	public void savingAndReadingAgainKeepsTheMacro() {
		Library lib = new Library("l", NESTED);
		Library again = new Library("l", lib.toString());
		assertEquals(1, again.getMacros().size());
		assertEquals(lib.getMacros().get(0).getValue(), again.getMacros().get(0).getValue());
	}

	@Test
	public void endInAVelocityCommentOrEscapedIsNotCounted() {
		String body = "a ## no #end here\n #* nor #end here *# \\#end b ";
		Library lib = new Library("l", "#macro( one )" + body + "#{end}");
		assertEquals(1, lib.getMacros().size());
		assertEquals(body, lib.getMacros().get(0).getValue());
	}
}
