package us.bringardner.parley.sql.plot;

import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeListener;
import javax.swing.event.ChangeEvent;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import us.bringardner.parley.sql.PlotDialog.ChartType;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class TestFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TestFrame frame = new TestFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public TestFrame() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));
		
		JPanel controlPanel = new JPanel();
		contentPane.add(controlPanel, BorderLayout.NORTH);
		
		controlPanel.add(new JLabel("Min Percent"));
		SpinnerNumberModel model = new SpinnerNumberModel(1.0,1.0, 360, 1.0);		
		JSpinner minPercSpinner = new JSpinner(model);
		minPercSpinner.setToolTipText("Min percent");
		controlPanel.add(minPercSpinner);
		
		
		controlPanel.add(new JLabel("Max Percent"));		
		model = new SpinnerNumberModel(360.0,1.0, 360, 1.0);
		JSpinner maxPercSpinner = new JSpinner(model);
		maxPercSpinner.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
			}
		});
		maxPercSpinner.setToolTipText("Max percent");
		controlPanel.add(maxPercSpinner);
		
		JComboBox<ChartType> chartTypeComboBox = new JComboBox<ChartType>();
		chartTypeComboBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actioChartTypChanged();
			}
		});
		chartTypeComboBox.setModel(new DefaultComboBoxModel<ChartType>(ChartType.values()));
		controlPanel.add(chartTypeComboBox);
		
	}

	protected void actioChartTypChanged() {
		// TODO Auto-generated method stub
		
	}

}
