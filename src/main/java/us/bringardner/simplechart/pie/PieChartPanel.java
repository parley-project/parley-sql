package us.bringardner.simplechart.pie;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;
import java.util.List;

import javax.swing.ToolTipManager;

import us.bringardner.parley.simplechart.ChartPanel;
import us.bringardner.parley.simplechart.IDataset;
import us.bringardner.parley.simplechart.ISeries;

import us.bringardner.simplechart.pie.PieDataset.PieSlice;



public class PieChartPanel extends ChartPanel {

	private static final long serialVersionUID = 1L;
	public static final String SELECTED = "selected";
	private Point selectedPoint;


	public PieChartPanel() {		

		ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
		ToolTipManager.sharedInstance().setInitialDelay(0);
		setShowAxis(false);
		addMouseListener(new MouseAdapter() {




			@Override
			public void mousePressed(MouseEvent e) {

				PieDataset dataset = (PieDataset) getDataset();
				for (int idx = 0; idx < dataset.slices.length; idx++) {

					PieSlice slice =dataset. slices[idx];

					if( slice != null ) {
						Point point = e.getPoint();		
						if( slice.transform != null ) {
							try {
								AffineTransform tx = slice.transform.createInverse();
								point.x += tx.getTranslateX();
								point.y += tx.getTranslateY();
							} catch (NoninvertibleTransformException e1) {
							}
						}

						if(slice.arc.contains(point)) {
							dataset.selected = slice;

							selectedPoint = point;
							e.consume();
							updateUI();
							firePropertyChange(SELECTED, false, true);					
							return;
						}
					}
				}				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				PieDataset dataset = (PieDataset) getDataset();
				if( dataset.selected != null ) {
					dataset.selected = null;
					firePropertyChange(SELECTED,  true,false);					
					updateUI();
				}
			}
		});

		addMouseMotionListener(new MouseAdapter() {
			@Override
			public void mouseDragged(MouseEvent e) {
				PieDataset dataset = (PieDataset) getDataset();
				if( dataset.selected != null ) {
					Point p = e.getPoint();
					if( selectedPoint != null ) {
						double deltaX = p.x - selectedPoint.x ;
						double deltaY = p.y - selectedPoint.y ;
						AffineTransform move =  AffineTransform.getTranslateInstance(deltaX, deltaY);
						if( dataset.selected.transform == null ) {
							dataset.selected.transform = move;
						} else {
							dataset.selected.transform.concatenate(move);
						}							
					}
					selectedPoint = p;
					updateUI();
				} 

			}

			@Override
			public void mouseMoved(MouseEvent e) {
				Point point = e.getPoint();

				PieDataset dataset = (PieDataset) getDataset();
				List<ISeries> series = dataset.getSeries();

				if(dataset.slices != null ) {					
					for (int idx = 0; idx < dataset.slices.length; idx++) {
						PieSlice slice = dataset.slices[idx];
						if( slice != null && slice.arc.contains(point)) {
							ISeries s = series.get(idx);
							String tip = String.format("<html>%s<br>%.2f&#37;</html>", 
									s.getName(),
									((dataset.totals[idx]/dataset.total)*100.0)
									)
									;

							setToolTipText(tip+"%");								

							e.consume();
							return;
						}
					}
					setToolTipText("");						
				}
			}
		});

	}


	@Override
	public void setDataset(IDataset dataset) {
		if (!(dataset instanceof PieDataset) ){
			throw new RuntimeException("Only PieDataset is supported by the PieChartPanel.");			
		}
		super.setDataset(dataset);
	}
}
