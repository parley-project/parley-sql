package us.bringardner.parley.sql;

import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import us.bringardner.parley.simplechart.ISeries;
import us.bringardner.parley.simplechart.Series;

public class SeriesEditPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	
	private JCheckBox showSeriesCheckbox;
	private JCheckBox showIconCheckbox;
	private JCheckBox showValueCHeckbox;
	private JCheckBox showLineCHeckbox;
	
	public ISeries getSeries() {
		ISeries ret = new Series(showSeriesCheckbox.getText());
		ret.setVisable(showSeriesCheckbox.isSelected());
		ret.setShowIconOverride(showIconCheckbox.isSelected());
		ret.setShowValueOverride(showValueCHeckbox.isSelected());
		ret.setDrawLine(showLineCHeckbox.isSelected());
		
		return ret;
	}
	
		
	/**
	 * Create the panel.
	 */
	public SeriesEditPanel(ISeries series) {
		setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
		
		
		String name= series.getName();
		if( name == null ) {
			name = "";
		}
		
		showSeriesCheckbox = new JCheckBox(name);
		showSeriesCheckbox.setHorizontalTextPosition(SwingConstants.LEFT);
		showSeriesCheckbox.setPreferredSize(new Dimension(150,20));
		showSeriesCheckbox.setSelected(series.isVisable());
		add(showSeriesCheckbox);
		
		showIconCheckbox = new JCheckBox("Show Icon");
		showIconCheckbox.setHorizontalTextPosition(SwingConstants.LEFT);
		showIconCheckbox.setPreferredSize(new Dimension(100,20));
		showIconCheckbox.setSelected(series.isShowIconOverride());
		add(showIconCheckbox);
		
		showValueCHeckbox = new JCheckBox("Show Value");
		showValueCHeckbox.setHorizontalTextPosition(SwingConstants.LEFT);
		showValueCHeckbox.setSelected(series.isShowValueOverride());
		add(showValueCHeckbox);
		
		showLineCHeckbox = new JCheckBox("Show Line");
		showLineCHeckbox.setHorizontalTextPosition(SwingConstants.LEFT);
		showLineCHeckbox.setSelected(series.isDrawLine());
		add(showLineCHeckbox);
	}
}
