package us.bringardner.parley.sql;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.prefs.Preferences;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import us.bringardner.parley.simplechart.BarSeries;
import us.bringardner.parley.simplechart.ChartPanel;
import us.bringardner.parley.simplechart.Dataset;
import us.bringardner.parley.simplechart.DefaultXLabelRenderer;
import us.bringardner.parley.simplechart.DefaultYLabelRenderer;
import us.bringardner.parley.simplechart.IDataset;
import us.bringardner.parley.simplechart.ISample;
import us.bringardner.parley.simplechart.ISeries;
import us.bringardner.parley.simplechart.LabelRenderer;
import us.bringardner.parley.simplechart.Series;
import us.bringardner.parley.simplechart.shape.MyShape;
import us.bringardner.parley.sql.ParleySqlApplication.PlotContext;

import us.bringardner.simplechart.pie.PieChartPanel;
import us.bringardner.simplechart.pie.PieDataset;
import us.bringardner.simplechart.pie.PieDataset.PieSlice;


public class PlotDialog extends JDialog {

	private static final System.Logger LOG = System.getLogger(PlotDialog.class.getName());

	private static Preferences prefs = Preferences.userRoot().node("com/jdbctool");

	public enum ChartType {Line,Bar,Pie};


	public final static String usage_query = "\n"
			+ "\n"
			+ "SELECT  concat(\n"
			+ "		\n"
			+ "		HomeAutomation.device.name,\n"
			+ "		\n"
			+ "		\n"
			+ "		'(',\n"
			+ "		HomeAutomation.electric_usage.channelNum,\n"
			+ "		')',\n"
			+ "		 (\n"
			+ "			select ifnull( HomeAutomation.channel.name ,'')\n"
			+ "			from HomeAutomation.channel\n"
			+ "			where HomeAutomation.channel.deviceGid = HomeAutomation.electric_usage.deviceGid\n"
			+ "				and HomeAutomation.channel.channelNum = HomeAutomation.electric_usage.channelNum\n"
			+ "		)\n"
			+ "	) as deviceName,\n"
			+ "	max(HomeAutomation.electric_usage.date_time) as dt,\n"
			+ "	\n"
			+ "	month(HomeAutomation.electric_usage.date_time) as month,\n"
			+ "	year(HomeAutomation.electric_usage.date_time) as year,\n"
			+ "	day(HomeAutomation.electric_usage.date_time) as day,\n"
			+ "	\n"
			+ "	sum((amount*(select HomeAutomation.channel.channelMultiplier \n"
			+ "		from HomeAutomation.channel\n"
			+ "		where HomeAutomation.channel.deviceGid = HomeAutomation.electric_usage.deviceGid\n"
			+ "			and HomeAutomation.channel.channelNum = HomeAutomation.electric_usage.channelNum\n"
			+ "	)*60)) as amount\n"
			+ "	\n"
			+ "FROM HomeAutomation.electric_usage,HomeAutomation.device\n"
			+ "where  HomeAutomation.device.deviceGid  = HomeAutomation.electric_usage.deviceGid\n"
			+ "	and HomeAutomation.electric_usage.scaleid = 2\n"
			+ "	and HomeAutomation.electric_usage.amount > 0\n"
			+ "	and HomeAutomation.electric_usage.date_time > timestamp('2024-03-05 17:00:00')\n"
			+ "	/*and HomeAutomation.electric_usage.date_time between timestamp('2024-03-05 00:00:00') and timestamp('2024-03-06 00:00:00') */\n"
			+ "	and HomeAutomation.electric_usage.channelNum != '1,2,3'\n"
			+ "	\n"
			+ "group by \n"
			+ "		year,month,day,\n"
			+ "		HomeAutomation.electric_usage.deviceGid,		\n"
			+ "		HomeAutomation.electric_usage.channelNum\n"
			+ "		\n"
			+ "		\n"
			+ "order by  \n"
			+ "		dt,year,month,day,\n"
			+ "		HomeAutomation.electric_usage.deviceGid,\n"
			+ "		HomeAutomation.electric_usage.channelNum \n"
			+ "	"
			+ "";

	private static final long serialVersionUID = 1L;

	
	public static class BarDataset extends Dataset {
		
		class Scope {
			Double min;
			Double max;
			
			public Scope(double min, double max) {
				this.max = max;
				this.min = min;
			}			
		}
		
		Scope scopeX = null;
		Scope scopeY = null;
		
		@Override
		public double getMaxX() {
			double ret = super.getMaxX();
			if( scopeX != null && scopeX.max != null && ret < scopeX.max) {
				ret = scopeX.max;
			}
			return ret;
		}
		
		@Override
		public double getMinX() {
			double ret = super.getMinX();
			if( scopeX != null && scopeX.min != null && ret < scopeX.min) {
				ret = scopeX.min;
			}
			
			return ret;
		}
		
		@Override
		public double getMaxY() {
			double ret = super.getMaxY();
			if( scopeY != null && scopeY.max != null && ret < scopeY.max) {
				ret = scopeY.max;
			}
			return ret;
		}
		
		@Override
		public double getMinY() {
			double ret = super.getMinY();
			if( scopeY != null && scopeY.min != null && ret < scopeY.min) {
				ret = scopeY.min;
			}
			
			return ret;
		}

		public void setScope() {
			scopeX = new Scope(getMinX(),getMaxX());
			scopeY = new Scope(getMinY(),getMaxY());
		}
		
	};
	
	private ChartPanel chart;
	private ChartType chartType=ChartType.Line;

	private static int [] columnWidths = null;
	private JTable legendTable;

	private double minPercent = 1;
	private double maxPercent = 100;


	private JButton iconsOnbutton;

	private JButton iconsOffbutton;

	private JButton linesOnButton;

	private JButton linesOffButton;

	private JButton valuesOnButton;

	private JButton valuesOffButton;

	private JButton resetButton;

	private JComboBox<ChartType> chartTypeComboBox;

	private JScrollPane scrollPane;

	private PlotContext plotContext;

	private JPanel percPanel;

	protected int lineWidth=1;

	protected int barWidth=10;

	private JPanel barWidthPanel;

	private JPanel lineWidthPanel;

	static {
		try {
			byte [] p = prefs.getByteArray("", null);
			if( p != null ) {
				columnWidths = new int[p.length];
				for (int idx = 0; idx < p.length; idx++) {
					columnWidths[idx] = (int)p[idx];
				}
			}

		} catch (Exception e) {
			// TODO: handle exception
		}
	}


	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			PlotDialog dialog = new PlotDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/test?serverTimezone=EST&useSSL=false&autoReconnect=true", "user", System.getenv("JDBCTOOL_TEST_PASSWORD"));
			Statement stmt = con.createStatement();
			ResultSet rs = stmt.executeQuery(usage_query);
			Map<Integer,Integer> f1 = new HashMap<Integer, Integer>();
			f1.put(1,6);
			PlotContext ctx = new PlotContext();
			ctx.type = ChartType.Pie;
			ctx.name = "deviceName";
			ctx.data = "amount";
			ctx.yaxis = "dt";
			//ctx.yformat = new  CurrencyYLabelRenderer();


			dialog.showDialog(rs,ctx);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static Series createRandomDateSeries(String name) {
		//SimpleDateFormat fmt = new SimpleDateFormat("yyyy-dd-MM HH:mm");
		Series ret = new Series(name);
		Random ra = new Random();
		//  how many samples
		int len = ra.nextInt(20);
		while(len < 10 ) {
			len = ra.nextInt(20);
		}

		Calendar cal = Calendar.getInstance();

		for(int idx=0; idx < len; idx++ ) {
			int x = ra.nextInt(500);
			int minutes = ra.nextInt(50);
			cal.add(Calendar.MINUTE, minutes);

			ret.addSample(cal.getTimeInMillis(),x);
		}
		return ret;
	}

	/**
	 * Create the dialog.
	 */
	public PlotDialog() {
		setBounds(100, 100, 2000, 847);
		getContentPane().setLayout(new BorderLayout());

		Series s = createRandomDateSeries("Price");
		s.clear();
		Calendar cal = Calendar.getInstance();
		s.addSample(cal.getTimeInMillis(),20);
		cal.add(Calendar.DAY_OF_MONTH, 1);

		s.addSample(cal.getTimeInMillis(),24);
		cal.add(Calendar.DAY_OF_MONTH, 1);
		s.addSample(cal.getTimeInMillis(),16);
		cal.add(Calendar.DAY_OF_MONTH, 1);
		s.addSample(cal.getTimeInMillis(),38);



		JPanel buttonPane = new JPanel();
		buttonPane.setLayout(new FlowLayout(FlowLayout.CENTER));
		getContentPane().add(buttonPane, BorderLayout.SOUTH);

		JButton okButton = new JButton("Close");
		okButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		buttonPane.add(okButton);
		getRootPane().setDefaultButton(okButton);

		scrollPane = new JScrollPane();
		getContentPane().add(scrollPane, BorderLayout.NORTH);
		chart = new ChartPanel();
		
		chart.setDataset(new Dataset());


		scrollPane.setViewportView(chart);
		getContentPane().add(scrollPane,BorderLayout.CENTER);

		JPanel controlPanel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) controlPanel.getLayout();
		flowLayout.setAlignment(FlowLayout.LEFT);
		getContentPane().add(controlPanel, BorderLayout.NORTH);

		chartTypeComboBox = new JComboBox<ChartType>();
		chartTypeComboBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionChartTypChanged();
			}
		});
		chartTypeComboBox.setModel(new DefaultComboBoxModel<ChartType>(ChartType.values()));
		controlPanel.add(chartTypeComboBox);

		JButton editSeriesButton = new JButton("Hide All");
		editSeriesButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionHideAll();
			}
		});
		controlPanel.add(editSeriesButton);

		JButton btnNewButton = new JButton("Show All");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowAll();
			}
		});
		controlPanel.add(btnNewButton);

		iconsOnbutton = new JButton("Icons on");
		iconsOnbutton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowIcons(true);
			}
		});
		controlPanel.add(iconsOnbutton);

		iconsOffbutton = new JButton("Icons off");
		iconsOffbutton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowIcons(false);
			}
		});
		controlPanel.add(iconsOffbutton);

		linesOnButton = new JButton("Lines on");
		linesOnButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowLines(true);
			}
		});
		controlPanel.add(linesOnButton);

		linesOffButton = new JButton("Lines off");
		linesOffButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowLines(false);
			}
		});
		controlPanel.add(linesOffButton);

		valuesOnButton = new JButton("Values on");
		valuesOnButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowValues(true);
			}
		});
		controlPanel.add(valuesOnButton);

		valuesOffButton = new JButton("Values off");
		valuesOffButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionShowValues(false);
			}
		});
		controlPanel.add(valuesOffButton);

		resetButton = new JButton("Reset");
		resetButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionReset();
			}
		});
		controlPanel.add(resetButton);

		percPanel= new JPanel();
		controlPanel.add(percPanel);
		
		percPanel.add(new JLabel("Min Percent"));

		SpinnerNumberModel model1 = new SpinnerNumberModel(minPercent,0.0, 100, 1.0);		
		JSpinner minPercSpinner = new JSpinner(model1);
		minPercSpinner.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				minPercent = model1.getNumber().doubleValue();
				IDataset dataset = chart.getDataset();
				if (dataset instanceof PieDataset) {
					PieDataset pds = (PieDataset) dataset;
					pds.minPercent = minPercent;
					updateUI();
				}


				//System.out.println("min="+minPercent);
			}
		});
		minPercSpinner.setToolTipText("Min percent");
		percPanel.add(minPercSpinner);


		percPanel.add(new JLabel("Max Percent"));		
		SpinnerNumberModel model2 = new SpinnerNumberModel(maxPercent,0.0, 100, 1.0);
		JSpinner maxPercSpinner = new JSpinner(model2);
		maxPercSpinner.setToolTipText("Max percent");
		maxPercSpinner.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				maxPercent =model2.getNumber().doubleValue();
				IDataset dataset = chart.getDataset();
				if (dataset instanceof PieDataset) {
					PieDataset pds = (PieDataset) dataset;
					pds.maxPercent = maxPercent;
					
				}

				updateUI();

			}
		});

		percPanel.add(maxPercSpinner);

		barWidthPanel = new JPanel();
		controlPanel.add(barWidthPanel);
		
		 
		barWidthPanel.add(new JLabel("Bar Width"));		
		JSpinner barWidthSpinner = new JSpinner(new SpinnerNumberModel(barWidth,1, 20, 1.0));
		barWidthSpinner.addChangeListener(new ChangeListener() {
			

			public void stateChanged(ChangeEvent e) {
				barWidth = (int)((double)barWidthSpinner.getValue());

				IDataset dataset = chart.getDataset();
				List<ISeries> sreies = dataset.getSeries();

				if( sreies != null && sreies.size()>0) {
					ISeries series1 = sreies.get(0);

					if (series1 instanceof BarSeries) {
						for(ISeries s : sreies) {
							((BarSeries)s).setBarWidth(barWidth);
							s.setStrokeWidth(barWidth);
						}
					}
				}
				updateUI();
			}
		});
		barWidthPanel.add(barWidthSpinner);
		

		 lineWidthPanel = new JPanel();
		controlPanel.add(lineWidthPanel);
		
		
		lineWidthPanel.add(new JLabel("Line Width"));		
		JSpinner lineWidthSpinner = new JSpinner(new SpinnerNumberModel(lineWidth,1, 20, 1.0));
		lineWidthSpinner.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				lineWidth = (int)((double)lineWidthSpinner.getValue());
				

				IDataset dataset = chart.getDataset();
				List<ISeries> sreies = dataset.getSeries();

				if( sreies != null && sreies.size()>0) {
					ISeries series1 = sreies.get(0);

					if (series1 instanceof Series) {
						
						for(ISeries s : sreies) {						
							s.setStrokeWidth(lineWidth);
						}
					}
				}
				updateUI();
				
			}
		});
		lineWidthPanel.add(lineWidthSpinner);
					
		JScrollPane legendScrollPane = new JScrollPane();
		getContentPane().add(legendScrollPane, BorderLayout.WEST);

		legendTable = new JTable();
		
		legendTable.setModel(new DefaultTableModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				if(columnIndex == 0) {
					return String.class;
				} else {
					return Boolean.class;
				}				
			}

			@Override
			public int getColumnCount() {
				int ret = 5;
				if( chartType == ChartType.Pie) {
					ret =  3;
				} 
				//System.out.println("getColumnCount="+ret);
				return ret;
			}

			@Override
			public int getRowCount() {
				IDataset dataset = chart.getDataset();
				return dataset.getSeries().size();
			}

			@Override
			public String getColumnName(int column) {
				String ret = null;
				switch (column) {
				case 0:ret = "Name";break;
				case 1:ret = "Visible";break;
				case 2:ret = "Show Value";break;
				case 3:ret = "Show Icon";break;				
				case 4:ret = "Show Line";break;
				default:
					throw new IllegalArgumentException("Unexpected value: " + column);
				}
				return ret;
			}

			@Override
			public Object getValueAt(int row, int column) {
				Object ret = null;
				IDataset dataset = chart.getDataset();
				ISeries s = dataset.getSeries().get(row);
				switch (column) {
				case 0: ret = s.getName();break;
				case 1: ret = s.isVisable();break;
				case 2: ret = s.isShowValueOverride();break;
				case 3: ret = s.isShowIconOverride();break;				
				case 4: ret = s.isDrawLine();break;
				default:
					throw new IllegalArgumentException("Unexpected value: " + column);
				}
				return ret;
			}

			@Override
			public boolean isCellEditable(int row, int column) {				
				return column>0;
			}

			@Override
			public void setValueAt(Object aValue, int row, int column) {
				IDataset dataset = chart.getDataset();
				ISeries s = dataset.getSeries().get(row);

				if (aValue instanceof Boolean) {
					Boolean b = (Boolean) aValue;
					switch (column) {					
					case 1: s.setVisable(b);break;
					case 2: s.setShowValueOverride(b);break;
					case 3: s.setShowIconOverride(b);break;					
					case 4: s.setDrawLine(b);break;
					default:
						throw new IllegalArgumentException("Unexpected value: " + column);
					}	
					updateUI();
				}
			}
		});

		TableColumnModel tcm = legendTable.getColumnModel();
		int sz=tcm.getColumnCount();
		if( columnWidths == null ) {
			columnWidths = new int[sz];
		} else {
			for (int idx = 0; idx < sz; idx++) {
				tcm.getColumn(idx).setPreferredWidth(columnWidths[idx]);
			}			
		}

		for (int idx = 0; idx < sz; idx++) {

			tcm.getColumn(idx).addPropertyChangeListener(new PropertyChangeListener() {

				@Override
				public void propertyChange(PropertyChangeEvent evt) {
					if(evt.getPropertyName().equals("preferredWidth")) {

						Object src = evt.getSource();
						if (src instanceof TableColumn) {
							TableColumn tc = (TableColumn) src;
							int idx = tc.getModelIndex();
							int pw = (int)evt.getNewValue();							
							columnWidths[idx] = pw;							
						} else {
							LOG.log(System.Logger.Level.WARNING, "unknown src="+src);	
						}
					}
				}
			});
		}


		legendTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		legendScrollPane.setViewportView(legendTable);
		legendTable.setDefaultRenderer(String.class, new TableCellRenderer() {
			JLabel comp = new JLabel();
			String val;

			@Override
			public Component getTableCellRendererComponent(
					JTable table, 
					Object value, 
					boolean isSelected, 
					boolean hasFocus, 
					int row, 
					int column) {
				comp.setOpaque(true);
				comp.setForeground(Color.BLACK); 
				comp.setBackground(Color.WHITE); 

				
				if (value != null) {
					int iconSize = 15;
					val = value.toString();
					comp.setText(val);
					IDataset dataset = chart.getDataset();
					ISeries s = dataset.getSeries().get(row);
					BufferedImage img = new BufferedImage(iconSize, iconSize, BufferedImage.TYPE_4BYTE_ABGR);
					Graphics2D g = (Graphics2D) img.getGraphics();
					g.setColor(s.getColor());
					MyShape shape = s.getSampleIconRendere().getIcon();
					shape.draw(g, 6, 6, iconSize);
					g.dispose();
					ImageIcon icon = new ImageIcon(img);
					comp.setIcon(icon);
					if (dataset instanceof PieDataset) {
						PieDataset pds = (PieDataset) dataset;
						if( pds.selected != null ) {
							PieSlice slice = pds.slices[row];
							if( slice !=null && slice.arc.equals(pds.selected.arc)) {
								comp.setBackground(Color.RED);
							}
						}	
					}

				}

				return comp;
			}
		});

	}


	protected void actionChartTypChanged() {
		ChartType ctmp = (ChartType) chartTypeComboBox.getSelectedItem();
		if(chartType == null || ctmp != chartType) {
			barWidthPanel.setVisible(false);
			lineWidthPanel.setVisible(false);
			percPanel.setVisible(false);
			
			resetButton.setVisible(false);
			
			iconsOnbutton.setVisible(true);
			iconsOffbutton.setVisible(true);
			linesOnButton.setVisible(true);
			linesOffButton.setVisible(true);

			IDataset dataset = chart.getDataset();
			List<ISeries> series = dataset.getSeries();

			scrollPane.remove(chart);
			chart = new ChartPanel();
			
			switch (ctmp) {


			case Bar:
				barWidthPanel.setVisible(true);
				IDataset ds = new Dataset();
				
				for (int idx = 0; idx < series.size(); idx++) {
					ISeries s = series.get(idx);
					BarSeries bs = new BarSeries(s.getName()) {
						@Override
						public void render(IDataset dataset, Graphics2D g2, double minX, double maxX, double minY,	double maxY, int xlimit, int xpad, int ylimit, int ypad, boolean showValue,boolean showIcon) {
							
							Color color = getColor();
							if( color == null ) {
								color = Color.black;
							}
							
							Color background = getBackground();
							if( background == null ) {
								Color c = s.getColor();
								int red = 255-c.getRed();
								int green = 255-c.getGreen() ;
								int blue = 255-c.getBlue();
								if(red == 0 && green == 0 && blue == 0 ) {
									background = new Color(255,1,1);
								} else if(red == 255 && green == 255 && blue == 255 ) {
									background = new Color(0,254,254);
								} else {
									background = new Color(red,green,blue);
								}
							}
							
							LabelRenderer sampleLabelRenderer = getSampleLabelRenderer();
							g2.setStroke(new BasicStroke((float) getStrokeWidth()));
							int w = barWidth / 2;
							
							for(Map.Entry<Double, ISample> sample : getSamples().entrySet()) {
								double  xval = sample.getKey();
								double  yval = sample.getValue().asDouble();

								int x  = dataset.getPointFromValue(xval, xlimit,minX,maxX, xpad)+xpad;
								int yy = dataset.getPointFromValue(yval, ylimit,minY,maxY, ypad);
								int y  = ylimit-yy;
								g2.setColor(color);
								
								// from zero, or from the bottom on a log scale
								int base = dataset.isLogScale() ? ylimit : ylimit-dataset.getPointFromValue(0, ylimit,minY,maxY, ypad);
								int top = Math.min(y,base);
								int height = Math.abs(base-y);
								g2.fillRect(x-w, top, barWidth, height);
								
								if( background != null ) {
									g2.setColor(background);
									g2.drawRect(x-w, top, barWidth, height);										
								}
								
								
								if( isShowValueOverride()) {
									g2.setColor(color);
									sampleLabelRenderer.render(g2, x, y, yval);
								}
							}
						}
					};

					Map<Double, ISample> samples = s.getSamples();						
					bs.setSamples(samples);						
					copy(s,bs);
					bs.setBarWidth(barWidth);
					
					ds.addSeries(bs);
				}
				if (ds instanceof BarDataset) {
					BarDataset bds = (BarDataset) ds;
					bds.setScope();
				}
				dataset = ds;
				
				break;
			case Line:
				lineWidthPanel.setVisible(true);
				ds = new Dataset();
				for (int idx = 0; idx < series.size(); idx++) {
					ISeries s = series.get(idx);
					ISeries bs = new Series(s.getName());
					Map<Double, ISample> samples = s.getSamples();						
					bs.setSamples(samples);
					copy(s,bs);
					bs.setStrokeWidth(lineWidth);
					ds.addSeries(bs);
				}

				dataset = ds;
				break;
			case Pie:
				resetButton.setVisible(true);
				percPanel.setVisible(true);
				iconsOnbutton.setVisible(false);
				iconsOffbutton.setVisible(false);
				linesOnButton.setVisible(false);
				linesOffButton.setVisible(false);

				scrollPane.remove(chart);
				chart = new PieChartPanel();
				chart.addPropertyChangeListener(PieChartPanel.SELECTED, new PropertyChangeListener() {

					@Override
					public void propertyChange(PropertyChangeEvent evt) {
						legendTable.updateUI();		
					}
				});

				scrollPane.setViewportView(chart);
				PieDataset tmp = new PieDataset() {
					@Override
					public void render(Graphics2D g, int xlimit, int xpad, int ylimit, int ypad, boolean showValue,boolean showIcon) {
						super.render(g, xlimit, xpad, ylimit, ypad, showValue, showIcon);						
						PlotDialog.this.setTitle("Total = "+chart.getYLabelRenderer().format(total));
					}
				};
				
				tmp.setSeries(dataset.getSeries());
				tmp.maxPercent = maxPercent;
				tmp.minPercent = minPercent;
				dataset = tmp;


				break;
			default:
				throw new IllegalArgumentException("Unexpected ChartType: " + ctmp);
			}
			chartType = ctmp;
			chart.setDataset(dataset);
			configureChart(chart);
			scrollPane.setViewportView(chart);
			chart.setShowIcon(false);
			chart.setShowLedger(false);
			chart.setShowSampleValue(false);

			updateUI();
		}

	}

	
	private void configureChart(ChartPanel chart2) {

		chart2.setXLabelRenderer(plotContext.xformat);
		chart2.setYLabelRenderer(plotContext.yformat);

		chart2.setShowIcon(false);
		chart2.setShowSampleValue(false);
		chart2.setShowLedger(false);
		if( plotContext.sampleFormat != null ) {
			for(ISeries s : chart2.getDataset().getSeries()) {
				s.setSampleLabelRenderer(plotContext.sampleFormat);
			}
		}

	}

	private void copy(ISeries from, ISeries to) {
		to.setBackground(from.getBackground());
		to.setColor(from.getColor());
		to.setDrawLine(from.isDrawLine());
		to.setIconSize(from.getIconSize());
		to.setShowIconOverride(from.isShowIconOverride());
		to.setShowValueOverride(from.isShowValueOverride());
		to.setStrokeWidth(from.getStrokeWidth());
		to.setVisable(from.isVisable());


	}

	protected void actionReset() {
		IDataset ds = chart.getDataset();
		if (ds instanceof PieDataset) {
			PieDataset pds = (PieDataset) ds;
			for(PieSlice slice : pds. slices) {
				if( slice !=null ) {
					slice.transform = null;
				}
			}
			updateUI();	
		}

	}

	protected void actionShowValues(boolean b) {
		IDataset dataset = chart.getDataset();
		for(ISeries s : dataset.getSeries()) {
			s.setShowValueOverride(b);
		}
		updateUI();

	}

	protected void actionShowLines(boolean b) {
		IDataset dataset = chart.getDataset();
		for(ISeries s : dataset.getSeries()) {
			s.setDrawLine(b);
		}
		updateUI();

	}

	protected void actionShowIcons(boolean b) {
		IDataset dataset = chart.getDataset();
		for(ISeries s : dataset.getSeries()) {
			s.setShowIconOverride(b);
		}
		updateUI();


	}

	protected void actionHideAll() {
		IDataset dataset = chart.getDataset();
		for(ISeries s : dataset.getSeries()) {
			s.setVisable(false);
		}
		updateUI();

	}

	protected void actionShowAll() {
		IDataset dataset = chart.getDataset();
		for(ISeries s : dataset.getSeries()) {
			s.setVisable(true);
		}
		updateUI();		

	}

	

	private double getValueAsDecimal(ResultSetMetaData md,ResultSet rs, int idx) throws SQLException {
		Number ret = null;
		int type = md.getColumnType(idx);
		
		switch (type) {
		case Types.DOUBLE:ret = rs.getDouble(idx);break; 
		case Types.BIGINT:ret = rs.getInt(idx);break;
		case Types.BIT:ret = rs.getInt(idx);break;
		case Types.INTEGER:ret = rs.getInt(idx);break;
		case Types.DECIMAL:ret = rs.getDouble(idx);break;
		case Types.FLOAT:ret = rs.getDouble(idx);break;
		case Types.SMALLINT:ret = rs.getInt(idx);break;
		case Types.TINYINT:ret = rs.getInt(idx);break;
		case Types.DATE: ret = rs.getDate(idx).getTime();break;
		case Types.TIME: 		
		case Types.TIME_WITH_TIMEZONE:ret = rs.getTime(idx).getTime();break; 	
		case Types.TIMESTAMP:
		case Types.TIMESTAMP_WITH_TIMEZONE:ret = rs.getTimestamp(idx).getTime();break;
		default:
			throw new SQLException("Column "+idx+"("+type+") is NOT a number.");
		}
		return ret.doubleValue();
	}


	public void showDialog(ResultSet rs,PlotContext ctx) throws SQLException {
		this.plotContext = ctx;

		if( ctx.xformat == null ) {
			ctx.xformat = new DefaultXLabelRenderer();
		}
		
		if( ctx.yformat == null ) {
			ctx.yformat = new DefaultYLabelRenderer();
		}

		ChartType type = ctx.type;
		chartTypeComboBox.setSelectedItem(ctx.type);

		rs.beforeFirst();
		if( rs.next()) {
			scrollPane.remove(chart);
			ResultSetMetaData md = rs.getMetaData();
			IDataset dataset = new Dataset();
			if(ctx.type == ChartType.Pie) {
				chart = new PieChartPanel();
				dataset = new PieDataset();

			} else {
				chart = new ChartPanel();	
			}
			chart.setDataset(dataset);
			// -1 when the plot has no series column
			int seriesField = ctx.name == null ? -1 : findColIndex(ctx.name, md);
			int dataField = findColIndex(ctx.data, md);
			int yAxisField = findColIndex(ctx.yaxis,md);
			// without a series column a pie has a slice for each "by" value,
			// and other charts have one series named after the values
			boolean sliceByAxis = seriesField < 0 && type == ChartType.Pie;
			int row = 0;

			do {

				row++;
				// a pie slice label may be text
				double yValue = sliceByAxis ? row : getValueAsDecimal(md, rs, yAxisField);
				String name;
				if( seriesField >= 0 ) {
					name = ""+rs.getObject(seriesField);
				} else if( sliceByAxis ) {
					name = ""+rs.getObject(yAxisField);
				} else {
					name = ctx.data;
				}
				double xValue = getValueAsDecimal(md, rs, dataField);
				ISeries s = dataset.getSeiresByName(name);
				if( s == null ) {
					if(type == ChartType.Line || type == ChartType.Pie) {
						Series line = new Series(name);
						// show every row, even when two have the same x
						line.setKeepDuplicateX(true);
						s = line;
						s.setStrokeWidth(lineWidth);
					} else if(type == ChartType.Bar) {
						BarSeries s1 = new BarSeries(name);
						s1.setKeepDuplicateX(true);
						s1.setBarWidth(barWidth);
						s = s1;
					} else {
						throw new RuntimeException("Unknown chart type="+type);
					}						
					dataset.addSeries(s);
					
				}
				s.addSample(yValue, xValue);
			} while(rs.next());

			chartType = null;
			actionChartTypChanged();

			setModal(false);
			setVisible(true);
		}
	}

	private int findColIndex(String name, ResultSetMetaData md) throws SQLException {
		int ret = -1;
		for(int idx=1,sz=md.getColumnCount(); idx <= sz; idx++) {
			if( name.equals(md.getColumnLabel(idx))) {
				return idx;
			}			
			if( name.equals(md.getColumnName(idx))) {
				return idx;
			}

		}
		return ret;
	}

	protected void updateUI() {
		if( SwingUtilities.isEventDispatchThread()) {
			chart.updateUI();
			// redraw only: updateUI() replaces the table's mouse handling, and this can
			// be called while that is in the middle of a click on a checkbox
			legendTable.revalidate();
			legendTable.repaint();
		} else {
			SwingUtilities.invokeLater(()->updateUI());
		}

	}
}
