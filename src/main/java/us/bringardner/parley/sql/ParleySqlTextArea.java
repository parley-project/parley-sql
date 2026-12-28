package us.bringardner.parley.sql;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.text.BadLocationException;
import javax.swing.text.Document;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

public class ParleySqlTextArea extends RSyntaxTextArea {
	private static final long serialVersionUID = 1L;

	public ParleySqlTextArea() {
		super();
		setSyntaxEditingStyle(RSyntaxTextArea.SYNTAX_STYLE_SQL);
		setCodeFoldingEnabled(true);
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyTyped(KeyEvent e) {
				char c = e.getKeyChar();
				boolean keep = true;
				if( e.isControlDown()) {
					// P = 16,  F = 6 ,   S = 19
					if( c == 16 ) { // P
						keep = false;
						Document doc = getDocument();
						int dot = getCaretPosition();
						String left = null;
						String right = null;
						int ch = -1;
						try {right = doc.getText(dot, 1);	ch = right.charAt(0);} catch (BadLocationException e1) {			}
						if( ch != '(' && ch != ')') {
							try {left = doc.getText(dot--, 1);	ch = left.charAt(0);} catch (BadLocationException e1) {			}
						}
						switch (ch) {
						case '(':
							highlightMatching((char)ch, ')', dot+1, 1, doc,e.isShiftDown());
							break;
						case ')':
							highlightMatching((char)ch, '(', dot-1, -1, doc,e.isShiftDown());
							break;

						}
					} 
				}
				if( keep ) {
					super.keyPressed(e);
				} else {
					e.consume();
				}
			}

		});


	}
	
	protected boolean highlightMatching(char start,char end, int pos, int inc,Document doc,boolean select)  {
		boolean ret = false;
		int cnt = 1;
		int len= doc.getLength();
		int startPos = pos;
		try {
			while( pos >=0 && pos < len) {
				char c = doc.getText(pos, 1).charAt(0);
				if( c == start) {
					cnt++;
				} else if( c == end) {
					if( --cnt == 0 ) {
						setCaretPosition(pos);
						if( select ) {
							select(startPos, pos);
						}
						return true;
					}
				}
				pos+=inc;
			}
		} catch(BadLocationException e) {
		}
		return ret;
	}
}