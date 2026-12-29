/**
 * 
 */
package us.bringardner.parley.sql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * 
 */
public class TestHistory {

	public static File dataDir;
	
	public static final String _0 = "/*\n"
			+ "select deviceGid from HomeAutomation.channel\n"
			+ "where HomeAutomation.channel.channelNum = '1,2,3'\n"
			+ "	and HomeAutomation.channel.deviceGid = 307246\n"
			+ "\n"
			+ "\n"
			+ "update HomeAutomation.channel\n"
			+ "	set HomeAutomation.channel.name = ? \n"
			+ "\n"
			+ "select deviceGid from HomeAutomation.device\n"
			+ "where HomeAutomation.device.deviceGid = 307246\n"
			+ "\n"
			+ "\n"
			+ "SELECT HomeAutomation.device.deviceGid, HomeAutomation.device.manufacturerDeviceId, HomeAutomation.device.manufacturer, HomeAutomation.device.model, HomeAutomation.device.firmware\n"
			+ "FROM HomeAutomation.device\n"
			+ "WHERE HomeAutomation.device.deviceGid = 307246\n"
			+ "\n"
			+ "select count(1), max(HomeAutomation.electric_usage.date_time), HomeAutomation.electric_usage.scaleid\n"
			+ "from HomeAutomation.electric_usage\n"
			+ "group by HomeAutomation.electric_usage.scaleid\n"
			+ "\n"
			+ "update HomeAutomation.electric_usage\n"
			+ "set HomeAutomation.electric_usage.scaleid = 2\n"
			+ "where HomeAutomation.electric_usage.scaleid = 0\n"
			+ "\n"
			+ "\n"
			+ "delete from HomeAutomation.electric_usage\n"
			+ "where HomeAutomation.electric_usage.scaleid = 1\n"
			+ "\n"
			+ "ALTER TABLE HomeAutomation.scale CONVERT TO CHARACTER SET utf8 COLLATE utf8_bin;\n"
			+ "\n"
			+ "select * from HomeAutomation.scale where unit = 'm'\n"
			+ "delete from  HomeAutomation.scale where id = 6\n"
			+ "*/\n"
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
			+ "	and HomeAutomation.electric_usage.date_time >= now() - interval 7 day\n"
			+ "	and HomeAutomation.electric_usage.channelNum != '1,2,3'\n"
			+ "	/*  \n"
			+ "		main box2:2 == main box :7 are both water heater\n"
			+ "	  	main box2:1 hottub = main box:3\n"
			+ "	  	and  (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '8' )B\n"
			+ "	  */\n"
			+ "	and  not (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '3' )\n"
			+ "	and  not (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '7' )\n"
			+ "\n"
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
			+ "/*\n"
			+ "plot deviceName,amount\n"
			+ "as pie chart by dt\n"
			+ "yformat=currency\n"
			+ "sampleformat=currency\n"
			+ "*/		\n"
			+ "/*\n"
			+ "parameter 1 timestamp StartDate\n"
			+ "parameter 2 timestamp EndDate\n"
			+ "\n"
			+ "select max(HomeAutomation.electric_usage.date_time)\n"
			+ "from HomeAutomation.electric_usage\n"
			+ "*/\n"
			+ "\n"
			+ "\n"
			+ "/*select count(1) FROM HomeAutomation.electric_usage*/\n"
			+ "\n"
			+ "\n"
			+ "/*\n"
			+ "SELECT *\n"
			+ "FROM HomeAutomation.scale\n"
			+ "WHERE HomeAutomation.scale.id != 1 \n"
			+ "*/"
			;
	
	public static final String _1 = "/*\n"
			+ "select deviceGid from HomeAutomation.channel\n"
			+ "where HomeAutomation.channel.channelNum = '1,2,3'\n"
			+ "	and HomeAutomation.channel.deviceGid = 307246\n"
			+ "\n"
			+ "\n"
			+ "update HomeAutomation.channel\n"
			+ "	set HomeAutomation.channel.name = ? \n"
			+ "\n"
			+ "select deviceGid from HomeAutomation.device\n"
			+ "where HomeAutomation.device.deviceGid = 307246\n"
			+ "\n"
			+ "\n"
			+ "SELECT HomeAutomation.device.deviceGid, HomeAutomation.device.manufacturerDeviceId, HomeAutomation.device.manufacturer, HomeAutomation.device.model, HomeAutomation.device.firmware\n"
			+ "FROM HomeAutomation.device\n"
			+ "WHERE HomeAutomation.device.deviceGid = 307246\n"
			+ "\n"
			+ "select count(1), max(HomeAutomation.electric_usage.date_time), HomeAutomation.electric_usage.scaleid\n"
			+ "from HomeAutomation.electric_usage\n"
			+ "group by HomeAutomation.electric_usage.scaleid\n"
			+ "\n"
			+ "update HomeAutomation.electric_usage\n"
			+ "set HomeAutomation.electric_usage.scaleid = 2\n"
			+ "where HomeAutomation.electric_usage.scaleid = 0\n"
			+ "\n"
			+ "\n"
			+ "delete from HomeAutomation.electric_usage\n"
			+ "where HomeAutomation.electric_usage.scaleid = 1\n"
			+ "\n"
			+ "ALTER TABLE HomeAutomation.scale CONVERT TO CHARACTER SET utf8 COLLATE utf8_bin;\n"
			+ "\n"
			+ "select * from HomeAutomation.scale where unit = 'm'\n"
			+ "delete from  HomeAutomation.scale where id = 6\n"
			+ "*/\n"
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
			+ "	and HomeAutomation.electric_usage.date_time >= now() - interval 7 day\n"
			+ "	and HomeAutomation.electric_usage.channelNum != '1,2,3'\n"
			+ "	/*  \n"
			+ "		main box2:2 == main box :7 are both water heater\n"
			+ "	  	main box2:1 hottub = main box:3\n"
			+ "	  	and  (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '8' )B\n"
			+ "	  */\n"
			+ "	and  not (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '3' )B\n"
			+ "	and  not (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '7' )B\n"
			+ "\n"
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
			+ "/*\n"
			+ "plot deviceName,amount\n"
			+ "as pie chart by dt\n"
			+ "yformat=currency\n"
			+ "sampleformat=currency\n"
			+ "*/		\n"
			+ "/*\n"
			+ "parameter 1 timestamp StartDate\n"
			+ "parameter 2 timestamp EndDate\n"
			+ "\n"
			+ "select max(HomeAutomation.electric_usage.date_time)\n"
			+ "from HomeAutomation.electric_usage\n"
			+ "*/\n"
			+ "\n"
			+ "\n"
			+ "/*select count(1) FROM HomeAutomation.electric_usage*/\n"
			+ "\n"
			+ "\n"
			+ "/*\n"
			+ "SELECT *\n"
			+ "FROM HomeAutomation.scale\n"
			+ "WHERE HomeAutomation.scale.id != 1 \n"
			+ "*/"
			;
	
	public static final String _9 = "delete from FROM HomeAutomation.electric_usage\n"
			+ "	where  (HomeAutomation.device.name = 'main box' and HomeAutomation.electric_usage.channelNum = '8' )"
			+ "";
	
	/**
	 * @throws java.lang.Exception
	 */
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		File cwd = new File(".").getCanonicalFile();
		dataDir = new File(cwd,"src/test/resources");
		// History reads from a folder under the home folder: use a temporary one, so that
		// the test never touches the real history.  This must happen before History is loaded.
		String realHome = System.getProperty("user.home");
		File home = Files.createTempDirectory("history").toFile();
		System.setProperty("user.home", home.getPath());
		try {
			assertTrue("History was loaded before the test could move it", History.HOME.startsWith(home.getPath()));
		} finally {
			System.setProperty("user.home", realHome);
		}
		File folder = new File(History.HOME);
		folder.mkdirs();
		String name = ParleySqlApplication.PREF_HISTORY+"_Homeautomation";
		Files.copy(new File(dataDir, name).toPath(), new File(folder, name).toPath());
		// deleted in the reverse of this order, when the tests are over
		home.deleteOnExit();
		folder.deleteOnExit();
		new File(folder, name).deleteOnExit();
		System.out.println("setUpBeforeClass "+dataDir+" exisit="+dataDir.exists());
	}

	/**
	 * @throws java.lang.Exception
	 */
	@AfterClass
	public static void tearDownAfterClass() throws Exception {
		System.out.println("tearDownAfterClass");
	}

	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {
		System.out.println("setup");
	}

	/**
	 * @throws java.lang.Exception
	 */
	@After
	public void tearDown() throws Exception {
		System.out.println("tearDown");
	}

	
	private int [] buildRandom() {
		Random r = new Random();
		int sz = r.nextInt(100);
		int ret [] = new int[sz];
		
		for (int idx = 0; idx < ret.length; idx++) {
			ret[idx] = r.nextInt(10);
		}
		return ret;
	}
	
	@Test
	public void backticksAndBackslashesComeBack() throws Exception {
		String name = "history_as_typed";
		File file = new File(History.HOME, name);
		file.deleteOnExit();
		String sql = "select `id`\n\tfrom t where a = 'c:\\new\\t~'";
		History history = new History(name);
		history.addOrUpdate(sql);
		history.setWidths(sql, new int[] {1, 200});
		history.save();

		History read = new History(name);
		assertEquals(sql, read.getHistory().get(0));
		assertEquals(200, read.getColWidths(sql)[1]);

		// written the old way
		Files.writeString(file.toPath(), "100\nselect 1`from t\n");
		assertEquals("select 1\nfrom t", new History(name).getHistory().get(0));
	}

	@Test
	public void test() {
		if( dataDir == null ) {
			fail("dataDir is not set");
		}
		
		History history = new History(ParleySqlApplication.PREF_HISTORY+"_Homeautomation");
		List<String> data = history.getHistory();
		
		assertEquals(200, history.getMaxHistory());
		assertEquals(200, data.size());
		
		String exp = _0;
		String tmp = data.get(0);
		System.out.println(""+exp.length()+" - "+tmp.length());
		assertEquals(tmp.length(), exp.length());
		assertEquals(tmp, exp);
		exp = _1;
		 tmp = data.get(1);
		assertEquals(tmp, exp);
		
		exp = _9;
		 tmp = data.get(9);
		assertEquals(tmp, exp);
		
		 //  LOOK FOR HASHCODE COLLITION
		Map<Integer,String> map = new HashMap<>();
		
		int cnt = 0;
		for(String sql : history.getHistory()) {
			//System.out.println(sql);
			int key = sql.hashCode();
			if( !map.containsKey(key)) {
				map.put(key, sql);
				cnt++;
			} else {
				System.out.println("colition at cnt="+cnt);
			}
		}
		
		assertEquals(cnt, data.size());
		for(String sql1 : history.getHistory()) {
			int [] widths = buildRandom();
			String sql2 = append(sql1,widths);
			int eot = sql2.indexOf(History.EOT);
			String sql_1 = sql2.substring(0,eot);
			String sql_2 = sql2.substring(eot+1);
			assertEquals(sql1, sql_1);
			byte [] bytes = sql_2.getBytes();
			assertEquals(widths.length, bytes.length);
			for (int idx = 0; idx < bytes.length; idx++) {
				assertEquals((int)bytes[idx], widths[idx]);
			}			
			
		}

	}

	private String append(String sql,int[] random) {
		StringBuilder ret = new StringBuilder(sql);
		ret.append(History.EOT);
		for (int idx = 0; idx < random.length; idx++) {
			ret.append((char)random[idx]);
		}
		
		return ret.toString();
	}

}
