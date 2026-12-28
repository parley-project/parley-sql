package us.bringardner.parley.sql.plot;

import java.io.IOException;
import java.text.DateFormat;
import java.text.Format;
import java.text.NumberFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import us.bringardner.parley.simplechart.Dataset;
import us.bringardner.parley.simplechart.DefaultSampleLabelRenderer;
import us.bringardner.parley.simplechart.DefaultXLabelRenderer;
import us.bringardner.parley.simplechart.DefaultYLabelRenderer;
import us.bringardner.parley.simplechart.IDataset;
import us.bringardner.parley.simplechart.LabelRenderer;
import us.bringardner.parley.sql.ParleySqlApplication.PlotContext;


public class TestRegExpr extends Dataset implements IDataset {
	static String val = ""
			+ "Esc			: '\\'	;\n"
			+ "Colon			: ':'	;\n"

			+ "SQuote			: '\\''	;\n"
			+ "DQuote			: '\"'	;\n"
			+ "BQuote			: '`'	;\n"
			+ "LParen			: '('	;\n"
			+ "RParen			: ')'	;\n"
			+ "LBrace			: '{'	;\n"
			+ "RBrace			: '}'	;\n"
			+ "LBrack			: '['	;\n"
			+ "RBrack			: ']'	;\n"

			+ "Lt				: '<'	;\n"
			+ "Gt				: '>'	;\n"

			+ "Equal			: '='	;\n"
			+ "Question		: '?'	;\n"
			+ "Bang			: '!'	;\n"
			+ "Star			: '*'	;\n"
			+ "Slash			: '/'	;\n"
			+ "Percent		: '%'	;\n"
			+ "Caret			: '^'	;\n"
			+ "Plus			: '+'	;\n"
			+ "Minus			: '-'	;\n"
			+ "Underscore		: '_'	;\n"
			+ "Pipe			: '|'	;\n"
			+ "Amp			: '&'	;\n"
			+ "Dollar			: '$'	;\n"
			+ "Comma			: ','	;\n"
			+ "Semi			: ';'	;\n"
			+ "Dot			: '.'	;\n"
			+ "At				: '@'	;\n"
			+ "Pound			: '#'	;\n"
			+ "Tilde			: '~'	;";

	public static Pattern plotPattern = Pattern.compile(".*(plot(\\s+(?<name>\\w+)[,](?<data>\\w+))+\\s+as\\s+(?<type>\\w+)\\s+chart\\sby\\s+(?<yaxis>\\w+)).*");
	public static void main(String[] args) throws IOException {
		String puntuation = "[\\$\\.\\#\\%\\&\\*\\:0-9]";
		
		String plot = ".*("
				+ "plot(\\s+(?<name>\\w+)[,]"
				+ "(?<data>\\w+))+"
				+ "\\s+as\\s+"
				+ "(?<type>\\w+)"
				+ "\\s+chart"
				+ "\\sby"
				+ "\\s+(?<yaxis>\\w+)"
				+"("
					+ "(\\s+yformat\\s?=\\s?(?<yformat>(\\w|"+puntuation+")+))|"
					+ "(\\s+xformat\\s?=\\s?(?<xformat>(\\w|"+puntuation+")+))|"
					+ "(\\s+sampleformat\\s?=\\s?(?<sampleformat>(\\w|"+puntuation+")+))"
				+ ")*"
				+ ").*"
				;
		System.out.println(plot);
		
		plotPattern = Pattern.compile(plot);
				String mySql = "\n"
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
				+ "	hour((HomeAutomation.electric_usage.date_time)) as hour,\n"
				+ "	\n"
				+ "	sum((amount)) as amount,\n"
				+ "	sum((amount*0.114)) as price\n"
				+ "	\n"
				+ "FROM HomeAutomation.electric_usage,HomeAutomation.device\n"
				+ "where  HomeAutomation.device.deviceGid  = HomeAutomation.electric_usage.deviceGid\n"
				+ "	and HomeAutomation.electric_usage.scaleid = 2\n"
				+ "	and HomeAutomation.electric_usage.amount > 0\n"
				+ "	and HomeAutomation.electric_usage.date_time >= Now() - interval 1 day\n"
				+ "	and HomeAutomation.electric_usage.channelNum != '1,2,3'\n"
				+ "	\n"
				+ "	and not (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '7' )\n"
				+ "		\n"
				+ "group by \n"
				+ "		year,month,day,hour,\n"
				+ "		HomeAutomation.electric_usage.deviceGid,		\n"
				+ "		HomeAutomation.electric_usage.channelNum\n"
				+ "		\n"
				+ "		\n"
				+ "order by  \n"
				+ "		dt,year,month,day,hour,\n"
				+ "		HomeAutomation.electric_usage.deviceGid,\n"
				+ "		HomeAutomation.electric_usage.channelNum \n"
				+ "\n"
				+ "plot deviceName,price\n"
				+ "as pie chart by dt\n"
				
				+ "yformat=datetime\n"
				
				+ "sampleformat =currency\n"
				+ "xformat=%2.4f\n"
				+ "		";
		Matcher matcher = plotPattern.matcher(mySql);

		while (matcher.find()) {
			System.out.println("size="+matcher.groupCount());
			System.out.println("name: " + matcher.group("name"));  
			System.out.println("data: " + matcher.group("data"));  
			System.out.println("type: " + matcher.group("type"));
			System.out.println("yaxis: " + matcher.group("yaxis"));
			System.out.println("yformat: " + matcher.group("yformat"));
			System.out.println("xformat: " + matcher.group("xformat"));
			System.out.println("sampleformat: " + matcher.group("sampleformat"));


			PlotContext ctx = new PlotContext();
			System.out.println("xformat="+ getFormatter(ctx, "xformat", matcher));
			System.out.println("yformat="+ getFormatter(ctx, "yformat", matcher));
			System.out.println("sampleformat="+ getFormatter(ctx, "sampleformat", matcher));
				
		} 

		System.out.println("Done");
	}

	@SuppressWarnings("unused")
	static LabelRenderer getFormatter(PlotContext ctx,String name, Matcher matcher) {
		LabelRenderer ret = null;
		String fmt = matcher.group(name);
		if( fmt != null && !fmt.isBlank()) {
			FType type = null;
			try {
				type = FType.valueOf(fmt);	
			} catch (Exception e) {
			}
			

			Format f = null;

			if( type != null ) {
				switch(type) {
				case currency:f = NumberFormat.getCurrencyInstance(); break;
				case percent:f = NumberFormat.getPercentInstance();
				break;

				case date:f = DateFormat.getDateInstance(); break;
				case datetime:f = DateFormat.getDateTimeInstance(); break;
				case time:f = DateFormat.getDateTimeInstance(); break;

				default:
					ctx.errors.add(new RuntimeException("format type must be one of "+FType.values()+" not "+type));
					break;
				}
			} else {
				try {
					String tmp = String.format(fmt, 1234.5678);
				} catch (Exception e) {
					ctx.errors.add(e);
					return null;
				}
			}

			try {
				final Format formatObject = f;
				if(name.equals("yformat")) {
					ret = new DefaultYLabelRenderer() {
						@Override
						public String format(double value) {
							if( formatObject !=null) {
								return formatObject.format(value);
							}
							return String.format(fmt,value);
						}	
					};
				} else if(name.equals("xformat")) {
					ret = new DefaultXLabelRenderer() {
						@Override
						public String format(double value) {
							if( formatObject !=null) {
								return formatObject.format(value);
							}
							return String.format(fmt,value);
						}	
					};
				} else if(name.equals("sampleformat")) {
					ret = new DefaultSampleLabelRenderer() {
						@Override
						public String format(double value) {
							if( formatObject !=null) {
								return formatObject.format(value);
							}
							return String.format(fmt,value);
						}	
					};
				} else {
					throw new RuntimeException("format must be one of xformat,yformat or sampleformat) not "+name);
				}
			} catch (Throwable e) {
				ctx.errors.add(e);
			}
		}

		return ret;
	}

	


	enum FType {currency,percent,date,datetime,time};
}
