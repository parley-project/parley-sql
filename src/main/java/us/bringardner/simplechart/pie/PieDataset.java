package us.bringardner.simplechart.pie;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

import us.bringardner.parley.simplechart.Dataset;
import us.bringardner.parley.simplechart.ISample;
import us.bringardner.parley.simplechart.ISeries;



public class PieDataset extends Dataset {
	public class PieSlice {
		public Arc2D arc;
		public AffineTransform transform;

		public PieSlice(Arc2D arc) {
			this.arc = arc;
		}
	}
	
	 public PieSlice selected;
	 public double minPercent = 1;
	 public double maxPercent = 100;
	
	 public PieSlice[] slices = null;
	 public double total = 0;
	 public double totals [] = null;


	
	
	@Override
	public void render(Graphics2D g, int xlimit, int xpad, int ylimit, int ypad, boolean showValue,boolean showIcon) {
		List<ISeries> series = getSeries();
		if( totals == null || series.size() != totals.length) {
			totals = new double[series.size()];
			slices = new PieSlice[totals.length];
			
			for (int idx = 0; idx < totals.length; idx++) {
				double stotal = 0;
				for(ISample s : series.get(idx).getSamples().values()) {
					stotal += s.asDouble();
				}
				totals[idx] = stotal;
				total += stotal;
			}
		}

		Rectangle area = new Rectangle(xpad, ypad, xlimit, ylimit);
		g.setColor(Color.black);
		
		

		area.width = Math.min (xlimit-xpad,ylimit-ypad);
		area.height = area.width;
		
		double currentValue = 0.0;
		
		for (int idx = 0,sz=series.size(); idx < sz; idx++) {							
			ISeries s = series.get(idx);							
			double value = totals[idx];
			double perc = (value/total)*100.0;
			
			if(s.isVisable() && perc >= minPercent && perc <= maxPercent) {
				PieSlice slice = slices[idx];
				if( slice == null ) {
					double startAngle =  (currentValue * 360.0 / total);
					double arcAngle = ((value) * 360.0 / total);
					slice = new PieSlice( new Arc2D.Double(Arc2D.PIE));
					slice.arc.setFrame(area.x,area.y,area.width,area.height);
					slice.arc.setAngleStart(startAngle);
					slice.arc.setAngleExtent(arcAngle);
					slices[idx] = slice;					
				}
				AffineTransform tx = g.getTransform();
				
				if(selected !=null && slice.arc.equals(selected.arc)) {
					g.setColor(Color.red);
					g.setStroke(new BasicStroke(8));
				} else {
					g.setColor(Color.gray);
					g.setStroke(new BasicStroke(4));					
				}
				
				if( slice.transform != null ) {
					g.setTransform(slice.transform);
				}
			
				g.draw(slice.arc);
				g.setColor(s.getColor());
				g.fill(slice.arc);
				if(s.isShowValueOverride()) {
					Rectangle2D bounds = slice.arc.getBounds2D();
					double cx = bounds.getCenterX();
					double cy = bounds.getCenterY();
					String str = s.getSampleLabelRenderer().format(value);
					int w = g.getFontMetrics().stringWidth(str);
					Color c = s.getColor();
					int red = 255-c.getRed();
					int green = 255-c.getGreen() ;
					int blue = 255-c.getBlue();
					
					g.setColor(new Color(red,green,blue));
					//g.setTransform(tx);
					//g.rotate( (curValue * 360.0 )/ total,cx,cy);
					
					g.drawString(str,(int)( cx-(w/2)), (int)cy);
				}
				g.setTransform(tx);
			} 
			 							
			currentValue += value;
		}
	}
	
	


}
