package us.bringardner.parley.sql.config;

import java.net.URI;

/**
 * The databases Parley SQL can fetch a driver for. Each driver is pinned to one
 * version and its SHA-256, so what gets loaded is exactly what was checked.
 */
public enum DriverCatalog {

	MYSQL("MySQL", "com/mysql/mysql-connector-j", "mysql-connector-j", "9.7.0",
			"0353648eaa1c91e0f4020c959abf756bc866ffd583df22ae6b6f6e0cbd43eb44",
			"com.mysql.cj.jdbc.Driver",
			"jdbc:mysql://localhost:3306/database"),
	MARIADB("MariaDB", "org/mariadb/jdbc/mariadb-java-client", "mariadb-java-client", "3.5.11",
			"42604178b9e57ec08ee0035079961516f086e455d0141f0b22c6eff29fb2fff4",
			"org.mariadb.jdbc.Driver",
			"jdbc:mariadb://localhost:3306/database"),
	POSTGRESQL("PostgreSQL", "org/postgresql/postgresql", "postgresql", "42.7.15",
			"9776fca62dfc84f312d5c1aff9791f6f3cf56d518a8eca4a3a8dca7a95ef8881",
			"org.postgresql.Driver",
			"jdbc:postgresql://localhost:5432/database"),
	SQLSERVER("SQL Server", "com/microsoft/sqlserver/mssql-jdbc", "mssql-jdbc", "13.6.3.jre11",
			"68d62bf746aebd53379d85d98dcf52f71c1ea959341f3e649bd15eedd43964a6",
			"com.microsoft.sqlserver.jdbc.SQLServerDriver",
			"jdbc:sqlserver://localhost:1433;databaseName=database"),
	SQLITE("SQLite", "org/xerial/sqlite-jdbc", "sqlite-jdbc", "3.55.0.0",
			"e3c658125a6faf6399baa84bb4418c739f4eab8266be9648c0c1a0df97ec2c0f",
			"org.sqlite.JDBC",
			"jdbc:sqlite:/path/to/database.db");

	private static final String REPOSITORY = "https://repo1.maven.org/maven2/";

	private final String label;
	private final String groupPath;
	private final String artifact;
	private final String version;
	private final String sha256;
	private final String driverClass;
	private final String sampleUrl;

	DriverCatalog(String label, String groupPath, String artifact, String version, String sha256,
			String driverClass, String sampleUrl) {
		this.label = label;
		this.groupPath = groupPath;
		this.artifact = artifact;
		this.version = version;
		this.sha256 = sha256;
		this.driverClass = driverClass;
		this.sampleUrl = sampleUrl;
	}

	public String getLabel() {
		return label;
	}

	public String getVersion() {
		return version;
	}

	public String getSha256() {
		return sha256;
	}

	public String getDriverClass() {
		return driverClass;
	}

	public String getSampleUrl() {
		return sampleUrl;
	}

	public String getFileName() {
		return artifact + "-" + version + ".jar";
	}

	public URI getDownloadUri() {
		return URI.create(REPOSITORY + groupPath + "/" + version + "/" + getFileName());
	}

	/** True if url is blank or still one of the samples, so it is safe to replace. */
	public static boolean isUntouchedUrl(String url) {
		if (url == null || url.trim().isEmpty()) {
			return true;
		}
		for (DriverCatalog d : values()) {
			if (d.sampleUrl.equals(url.trim())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return label;
	}
}
