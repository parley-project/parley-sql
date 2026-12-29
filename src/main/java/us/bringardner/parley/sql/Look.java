package us.bringardner.parley.sql;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Taskbar;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStream;
import java.util.prefs.Preferences;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import us.bringardner.parley.brand.ParleyBrand;
import us.bringardner.swing.dialog.SettingsDialog;
import us.bringardner.swing.gradient.GradientLook;
import us.bringardner.swing.gradient.Theme;

/**
 * The Parley look: the brand's icons, and the theme and font chosen in Settings (swing-widgets'
 * gradient look, shared with the other Parley applications).
 */
final class Look {

	private static final System.Logger LOG = System.getLogger(Look.class.getName());

	private static final Preferences PREFS = Preferences.userNodeForPackage(Look.class);

	private Look() {
	}

	/** Call once, before any window is created. */
	static void install() {
		GradientLook.install(PREFS);
		colorTabs();
		ParleyBrand.installDefaultWindowIcons(null);
		if( Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
			Taskbar.getTaskbar().setIconImage(ParleyBrand.icon(512));
		}
		// every window and dialog gets the theme as it opens
		Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
			if( e.getID() == WindowEvent.WINDOW_OPENED && e.getSource() instanceof Window ) {
				dress((Window) e.getSource());
			}
		}, AWTEvent.WINDOW_EVENT_MASK);
	}

	static void showSettings(Window owner) {
		if( SettingsDialog.showDialog(owner, PREFS)) {
			colorTabs();
			for (Window window : Window.getWindows()) {
				SwingUtilities.updateComponentTreeUI(window);
				styleEditors(window);
			}
		}
	}

	/**
	 * The tabs in the theme's colors.  The gradient look leaves them alone, and outside macOS they
	 * would stay pale blue, too pale for a dark theme's text.  macOS draws its own.
	 */
	static void colorTabs() {
		if( UIManager.getLookAndFeel().getName().equals("Mac OS X")) {
			return;
		}
		Theme theme = Theme.current();
		UIManager.put("TabbedPane.contentOpaque", Boolean.FALSE);
		UIManager.put("TabbedPane.selected", new ColorUIResource(theme.getStart()));
		UIManager.put("TabbedPane.unselectedBackground", new ColorUIResource(theme.getEnd()));
		UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(theme.getStart()));
	}

	private static void dress(Window window) {
		if( window instanceof RootPaneContainer && !isStandardDialog(((RootPaneContainer) window).getContentPane())) {
			GradientLook.apply((RootPaneContainer) window);
			window.revalidate();
			window.repaint();
		}
		styleEditors(window);
	}

	/** Message boxes and file choosers paint themselves, in the theme's colors already. */
	private static boolean isStandardDialog(Container content) {
		for (Component c : content.getComponents()) {
			if( c instanceof JOptionPane || c instanceof JFileChooser ) {
				return true;
			}
		}
		return false;
	}

	/** The SQL editors have their own colors, so the theme has to be given to them. */
	private static void styleEditors(Container container) {
		for (Component c : container.getComponents()) {
			if( c instanceof RSyntaxTextArea ) {
				style((RSyntaxTextArea) c);
			} else if( c instanceof Container ) {
				styleEditors((Container) c);
			}
		}
	}

	static void style(RSyntaxTextArea editor) {
		Theme theme = Theme.current();
		String colors = "/org/fife/ui/rsyntaxtextarea/themes/"+(theme.isDark() ? "dark" : "default")+".xml";
		Font font = editor.getFont();
		try (InputStream in = RSyntaxTextArea.class.getResourceAsStream(colors)) {
			org.fife.ui.rsyntaxtextarea.Theme.load(in).apply(editor);
		} catch (IOException e) {
			LOG.log(System.Logger.Level.WARNING, "Can't load the editor colors: "+e);
		}
		// loading the colors also sets the font: keep the one it had
		editor.setFont(font);
		if( theme.isDark()) {
			editor.setBackground(theme.getField());
			editor.setForeground(theme.getFieldText());
			editor.setCaretColor(theme.getFieldText());
		}
		SwingUtilities.invokeLater(editor::repaint);
	}

	/** The color of a page button's arrow. */
	static Color pageArrow(boolean enabled) {
		if( !enabled ) {
			return Color.GRAY;
		}
		return Theme.current().isDark() ? Theme.current().getAccent() : Color.BLUE;
	}
}
