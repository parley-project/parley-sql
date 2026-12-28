package us.bringardner.parley.sql.datetime;

import java.awt.Point;
import java.util.Date;

public interface ICalendarDialog {

	void setTitle(String string);

	void setLocation(Point loc);

	Date showDialog(Date date);
	Date showDialog(Date date, Point p);

}
