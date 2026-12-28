package us.bringardner.parley.sql;

import java.awt.BorderLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class JdbcParameterPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTabbedPane tabbedPane;
	private MacroController jdbcMacroController;
	private JdbcParameterController jdbcParameterController;
	private JLabel lblRunntimeInformation;
	//private VelocityController velocityController;
	//private LibraryControlPanel libraryController;

	
		
	public MacroController getJdbcMacroController() {
		return jdbcMacroController;
	}



	public JdbcParameterController getJdbcParameterController() {
		return jdbcParameterController;
	}

	public void setRuntime(String msg) {
		lblRunntimeInformation.setText(msg);
	}


	/*
	public VelocityController getVelocityController() {
		return velocityController;
	}



	public LibraryControlPanel getLibraryController() {
		return libraryController;
	}
*/


	/**
	 * Create the panel.
	 */
	public JdbcParameterPanel(String profileName) {
		setLayout(new BorderLayout(0, 0));
		
		tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		add(tabbedPane, BorderLayout.CENTER);
		
		jdbcParameterController = new JdbcParameterController();
		tabbedPane.addTab("Parameters", null, jdbcParameterController, null);
		
		jdbcMacroController = new MacroController();
		tabbedPane.addTab("Replace", null, jdbcMacroController, null);
		
		//velocityController = new VelocityController();
		//tabbedPane.addTab("Velocity", null, velocityController, null);
		
		//libraryController = new LibraryControlPanel(profileName);
		//tabbedPane.addTab("Libraries", null, libraryController, null);
		
		lblRunntimeInformation = new JLabel("");
		add(lblRunntimeInformation, BorderLayout.NORTH);

	}

}
