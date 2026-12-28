package us.bringardner.parley.sql.plot;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class PlotTests {

	private static String usage_query = "\n"
			+ "SELECT  concat(\n"
			+ "		cast(HomeAutomation.electric_usage.deviceGid as char(10)),\n"
			+ "		'-',\n"
			+ "		HomeAutomation.electric_usage.channelNum,\n"
			+ "		 (\n"
			+ "			select ifnull( HomeAutomation.channel.name ,'')\n"
			+ "			from HomeAutomation.channel\n"
			+ "			where HomeAutomation.channel.deviceGid = HomeAutomation.electric_usage.deviceGid\n"
			+ "				and HomeAutomation.channel.channelNum = HomeAutomation.electric_usage.channelNum\n"
			+ "		)\n"
			+ "	) as deviceName,\n"
			+ "	\n"
			+ "	HomeAutomation.electric_usage.date_time,\n"
			+ "	(amount*(select HomeAutomation.channel.channelMultiplier \n"
			+ "		from HomeAutomation.channel\n"
			+ "		where HomeAutomation.channel.deviceGid = HomeAutomation.electric_usage.deviceGid\n"
			+ "			and HomeAutomation.channel.channelNum = HomeAutomation.electric_usage.channelNum\n"
			+ "	)*60) as amount\n"
			+ "	\n"
			+ "FROM HomeAutomation.electric_usage,HomeAutomation.device\n"
			+ "where  HomeAutomation.device.deviceGid  = HomeAutomation.electric_usage.deviceGid\n"
			+ "	and HomeAutomation.electric_usage.scaleid != 1\n"
			+ "	and HomeAutomation.electric_usage.amount > 0\n"
			+ "	and HomeAutomation.electric_usage.date_time between date('2024-02-26 00:00:00') and date('2024-02-27 00:00:00')\n"
			+ "	and HomeAutomation.electric_usage.channelNum != '1,2,3'\n"
			+ "	\n"
			+ "group by HomeAutomation.electric_usage.deviceGid,		\n"
			+ "		HomeAutomation.electric_usage.channelNum,\n"
			+ "		HomeAutomation.electric_usage.date_time\n"
			+ "		\n"
			+ "order by  HomeAutomation.electric_usage.deviceGid,HomeAutomation.electric_usage.channelNum, HomeAutomation.electric_usage.date_time \n"
			+ "";
	
	private static Connection con;
	

	@BeforeClass
	public static void beforeTests() throws SQLException {
		if( con == null || con.isClosed()) {
			con = DriverManager.getConnection("jdbc:mysql://localhost:3306/test?serverTimezone=EST&useSSL=false&autoReconnect=true", "user", System.getenv("JDBCTOOL_TEST_PASSWORD"));			
		}		
		System.out.println("Before class");
	}
	
	@AfterClass
	public static void afterTests() {
		if( con != null ) {
			try {
				con.close();
			} catch (Throwable e) {
			}
		}
		System.out.println("After class");
	}
	
	@Before
	public void beforeEach() throws IOException, SQLException, ClassNotFoundException {
		System.out.println("enter before each");
		
	}
	
	@After
	public void afterEach() {
		
		System.out.println("after each");
	}
	
	
	@Test
	public void test1() {
		System.out.println("In test1");
	}

	
}
