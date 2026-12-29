package us.bringardner.parley.sql.library;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import us.bringardner.parley.sql.ParleySqlTextArea;

public class MacroPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField nameTextField;
	private JTextField descriptionTextField;
	private JTextField parameterTextField;
	private ParleySqlTextArea editorPane;

	public static final String PROPERTY_DELETE = "PropertyDeleteMacro";
	public static final String PROPERTY_MINIMIZE = "PropertyMinimixe";
	public static final String PROPERTY_EXPAND = "PropertyExpand";
	private Macro macro;
	private int index=-1;




	public void setMacro(Macro macro, int index) {
		this.index = index;
		this.macro = macro;
		if( macro == null ) {
			macro = new Macro();
			macro.setAuthor( System.getProperty("user.name"));
		}
		editorPane.setText(macro.getValue());
		nameTextField.setText(macro.getName());
		descriptionTextField.setText(macro.getDescription());
		List<String> params = macro.getParameters();
		if( params.size()> 0 ) {
			StringBuilder tmp = new StringBuilder();
			for (String p : params) {
				tmp.append(p);
				tmp.append(' ');
			}
			parameterTextField.setText(tmp.toString());
		}

	}

	public Macro getMacro() { 
		return macro;
	}


	/**
	 * Create the panel.
	 * @param idx 
	 * @param macro 
	 */
	public MacroPanel(Macro macro, int idx) {

		setLayout(new BorderLayout(0, 0));

		//JScrollPane scrollPane = new JScrollPane();
		//add(scrollPane, BorderLayout.CENTER);

		editorPane = new ParleySqlTextArea();
		editorPane.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				actionFocusLost(e);
			}
		});
		//scrollPane.setViewportView(editorPane);
		add(editorPane, BorderLayout.CENTER);
		
		JPanel NorthPanel = new JPanel();
		add(NorthPanel, BorderLayout.NORTH);
		NorthPanel.setLayout(new GridLayout(3, 0, 0, 0));

		JPanel row1Panel = new JPanel();
		NorthPanel.add(row1Panel);
		row1Panel.setLayout(new BorderLayout(0, 0));

		JPanel namePanel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) namePanel.getLayout();
		flowLayout.setAlignment(FlowLayout.LEFT);
		row1Panel.add(namePanel);

		JLabel lblName = new JLabel("Name:");
		namePanel.add(lblName);

		nameTextField = new JTextField();
		nameTextField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				actionFocusLost(e);
			}
		});
		
		nameTextField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionFocusLost(null);
			}
		});
		namePanel.add(nameTextField);
		nameTextField.setColumns(30);

		JPanel buttonPanel = new JPanel();
		row1Panel.add(buttonPanel, BorderLayout.EAST);

		JButton minimizeButton = new JButton();
		minimizeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionMinimize();
			}
		});
		minimizeButton.setPreferredSize(new Dimension(20, 20));
		minimizeButton.setIcon(new ImageIcon(MacroPanel.class.getResource("/images/MinimizeBlue.png")));
		minimizeButton.setToolTipText("Minimize");
		buttonPanel.add(minimizeButton);

		JButton expandButton = new JButton();
		expandButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionExpand();
			}
		});
		expandButton.setPreferredSize(new Dimension(20, 20));
		expandButton.setIcon(new ImageIcon(MacroPanel.class.getResource("/images/ExpandBlue.png")));
		expandButton.setToolTipText("Expand");
		buttonPanel.add(expandButton);

		JButton deleteButton = new JButton();
		deleteButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionDelete();
			}
		});

		deleteButton.setPreferredSize(new Dimension(20, 20));
		deleteButton.setIcon(new ImageIcon(MacroPanel.class.getResource("/images/Delete.png")));
		deleteButton.setToolTipText("Delete");
		buttonPanel.add(deleteButton);

		JPanel row2Panel = new JPanel();
		NorthPanel.add(row2Panel);
		row2Panel.setLayout(new BorderLayout(0, 0));

		descriptionTextField = new JTextField();
		descriptionTextField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionFocusLost(e);
			}
		});
		descriptionTextField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				actionFocusLost(e);
			}
		});
		row2Panel.add(descriptionTextField, BorderLayout.CENTER);
		descriptionTextField.setColumns(10);

		JPanel panel = new JPanel();
		row2Panel.add(panel, BorderLayout.WEST);

		JLabel lblDescription = new JLabel("Description");
		panel.add(lblDescription);

		Component horizontalStrut = Box.createHorizontalStrut(22);
		panel.add(horizontalStrut);

		JPanel row3Panel = new JPanel();
		NorthPanel.add(row3Panel);
		row3Panel.setLayout(new BorderLayout(0, 0));

		JPanel panel_1 = new JPanel();
		row3Panel.add(panel_1, BorderLayout.WEST);

		JLabel lblParameters = new JLabel("Parameters");
		panel_1.add(lblParameters);

		Component horizontalStrut_1 = Box.createHorizontalStrut(20);
		panel_1.add(horizontalStrut_1);

		parameterTextField = new JTextField();
		parameterTextField.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionFocusLost(e);
			}
		});
		parameterTextField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				actionFocusLost(e);
			}
		});
		row3Panel.add(parameterTextField, BorderLayout.CENTER);
		parameterTextField.setColumns(10);
		setMacro(macro, idx);
	}



	protected void actionExpand() {
		firePropertyChange(PROPERTY_EXPAND, -1, index);
	}

	protected void actionMinimize() {
		firePropertyChange(PROPERTY_MINIMIZE, -1, index);
	}

	private void actionDelete() {
		firePropertyChange(PROPERTY_DELETE, -1, index);
	}

	/** Puts what has been typed into the macro, without waiting for the focus to move. */
	void commit() {
		actionFocusLost(null);
	}

	private void actionFocusLost(AWTEvent e) {
		if( macro != null ) {
			if( e == null ) {
				macro.setName(nameTextField.getText());
				macro.setDescription(descriptionTextField.getText());
				macro.setValue(editorPane.getText());
				updateParameters();
			} else if( e.getSource() == nameTextField) {
				macro.setName(nameTextField.getText());
			} else if( e.getSource() == descriptionTextField) {
				macro.setDescription(descriptionTextField.getText());
			} else if( e.getSource() == editorPane) {
				macro.setValue(editorPane.getText());
			} else if( e.getSource() == parameterTextField) {
				updateParameters();
			}
		}
	}

	private void updateParameters() {
		List<String> params = new ArrayList<>();
		String tmp = parameterTextField.getText();
		if( tmp != null ) {
			tmp = tmp.trim();
			String parts[] = tmp.split("\\s");
			for (String p : parts) {
				params.add(p);
			}
		}
		macro.setParameters(params);
		
	}

}
