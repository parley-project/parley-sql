package us.bringardner.parley.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Iterator;

public class TestTimestamp {

	public static void main(String[] args) throws SQLException {
		Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/test?serverTimezone=EST&useSSL=false&autoReconnect=true", "user", System.getenv("JDBCTOOL_TEST_PASSWORD"));
		try {

			Statement stmt = con.createStatement();
			ResultSet rs = stmt.executeQuery("select timestamp('2024-03-31','13:10:11');");
			while(rs.next()) {
				Object obj = rs.getObject(1);
				System.out.println(obj);
			}
		} finally {
			con.close();
		}
	}

}
