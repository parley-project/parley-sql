package us.bringardner.parley.sql.config;

import us.bringardner.parley.files.FileSource;
import java.io.IOException;

import us.bringardner.parley.sql.Background;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Driver;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

import us.bringardner.parley.sql.ParleySqlClassLoader;

import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import us.bringardner.parley.files.credentials.CredentialException;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class JarFileProfile {
	
	private static class Obfuscator extends XmlAdapter<String, String> {

	    @Override
	    public String unmarshal(String v) throws Exception {
	        return v == null ? v:new String(Base64.getDecoder().decode(v));
	    }

	    @Override
	    public String marshal(String v) throws Exception {
	        return v == null ? v:Base64.getEncoder().encodeToString(v.getBytes());
	    }
	}
	
	
	
	private String name;
	private String jarFilePath;
	private String user;
	// written to the config file only through getStoredPassword()
	@XmlTransient
	private String password;
	/** Where the saved password is kept, such as @keystore:parley-sql-... */
	@XmlTransient
	private String passwordRef;
	/** The password was set since it was read, so it isn't stored anywhere yet. */
	@XmlTransient
	private boolean passwordChanged;
	
	private String url;
	@XmlJavaTypeAdapter(JarFileProfile.Obfuscator.class)
	private String comment;
	private boolean savePassword;
	private String keepAliveSQL="";
	private int keepAliveTimeInSeconds;
	
	@XmlTransient
	private volatile Connection con;
	@XmlTransient
	private boolean scrollable;
	@XmlTransient
	private volatile ParleySqlClassLoader loader;

	
	public JarFileProfile(JarFileProfile profile) {
		this();
		name = profile.name;
		jarFilePath = profile.jarFilePath;
		user = profile.user;
		url = profile.url;
		password = profile.password;
		savePassword = profile.savePassword;
		passwordRef = profile.passwordRef;
		passwordChanged = profile.passwordChanged;
		comment = profile.comment;
		keepAliveSQL = profile.keepAliveSQL;
		keepAliveTimeInSeconds = profile.keepAliveTimeInSeconds;
	}

	public JarFileProfile() {

	}



	/**
	 * A password an older version saved in the config file.  It is only written back
	 * until it has been moved to the keystore.  A new password is never written here.
	 */
	@XmlElement(name = "password")
	@XmlJavaTypeAdapter(JarFileProfile.Obfuscator.class)
	private String getStoredPassword() {
		return savePassword && passwordRef == null && !passwordChanged ? password : null;
	}

	@SuppressWarnings("unused") // used by JAXB
	private void setStoredPassword(String storedPassword) {
		password = storedPassword;
	}

	@XmlElement(name = "passwordRef")
	private String getStoredPasswordRef() {
		return savePassword ? passwordRef : null;
	}

	@SuppressWarnings("unused") // used by JAXB
	private void setStoredPasswordRef(String ref) {
		passwordRef = ref;
		PasswordStore.remember(ref);
	}

	boolean hasOldStylePassword() {
		return savePassword && passwordRef == null && !passwordChanged && password != null && !password.isEmpty();
	}

	boolean needsStoring() {
		return passwordChanged && password != null && !password.isEmpty();
	}

	String getPasswordRef() {
		return passwordRef;
	}

	/** Records where the password is now kept. */
	void setPasswordRef(String ref) {
		passwordRef = ref;
		if( ref != null ) {
			passwordChanged = false;
		}
	}

	/** Save Password was unticked: keep the password in memory only. */
	void forgetPasswordRef() throws CredentialException {
		if( passwordRef != null ) {
			if( password == null ) {
				password = PasswordStore.read(passwordRef);
			}
			passwordRef = null;
			passwordChanged = true;
		}
	}

	/** Configurations written before April 2024 called jarFilePath "jarFile". */
	@XmlElement(name = "jarFile")
	private String getOldJarFile() {
		return null;
	}

	@SuppressWarnings("unused") // used by JAXB
	private void setOldJarFile(String oldJarFile) {
		if( jarFilePath == null ) {
			jarFilePath = oldJarFile;
		}
	}

	/** A password already in the config file stays there until the user unticks Save Password. */
	@SuppressWarnings("unused") // called by JAXB after reading a profile
	private void afterUnmarshal(Unmarshaller unmarshaller, Object parent) {
		if( passwordRef != null || (password != null && !password.isEmpty()) ) {
			savePassword = true;
		}
	}

	public String getKeepAliveSQL() {
		return keepAliveSQL;
	}

	public void setKeepAliveSQL(String sql) {
		this.keepAliveSQL = sql;
	}

	public int getKeepAliveTimeInSeconds() {
		return keepAliveTimeInSeconds;
	}

	public void setKeepAliveTimeInSeconds(int keepAliveTimeInSeconds) {
		this.keepAliveTimeInSeconds = keepAliveTimeInSeconds;
	}

	public boolean isSavePassword() {
		return savePassword;
	}

	public void setSavePassword(boolean savePassword) {
		this.savePassword = savePassword;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public boolean isScrollable() {
		return scrollable;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	/** The password, or the reference to it when it hasn't been read from the keystore. */
	public String getPassword() {
		return password != null ? password : passwordRef;
	}

	public void setPassword(String password) {
		if( Objects.equals(password, getPassword())) {
			return;
		}
		this.password = password;
		this.passwordRef = null;
		this.passwordChanged = true;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}



	public String getJarFilePath() {
		return jarFilePath;
	}

	public void setJarFilePath(String jarFile) {
		this.jarFilePath = jarFile;
	}

	public ParleySqlClassLoader getLoader() {
		return loader;
	}

	public boolean isClosed()  {
		try {
			return con == null || con.isClosed();
		} catch (SQLException e) {
			con = null;
			return true;
		}
	}

	public void connect() throws SQLException {
		
		if( loader != null ) {
			try {
				loader.close();
			} catch (Exception e) {
			}
		}
		
		if( jarFilePath == null || jarFilePath.isBlank()) {
			throw new SQLException("No driver is selected for profile '"+name+"'. Choose one in the driver list.");
		}
		
		JarFile jar = null;
		
		try {
			FileSource file = FileSource.of(jarFilePath);
			if( file.exists()) {
				jar = new JarFile();
				jar.setPath(file.getAbsolutePath());

			} else {
				jar = Configuration.getInstance().findJarByName(jarFilePath);
			}
		} catch (IOException e) {
			throw new SQLException("Can't read the driver '"+jarFilePath+"': "+e.getMessage(), e);
		}
		if( jar == null ) {
			throw new SQLException("The driver '"+jarFilePath+"' for profile '"+name+"' is not configured. Check Manage Jars.");
		}
		loader = jar.getLoader();
		java.sql.Driver driver=null;
		Throwable exp = null;

		try {
			String d = jar.getDriver();
			if( d == null || d.isBlank()) {
				List<String> list = loader.findDrivers();
				if( list !=null && list.size()>0) {
					d = list.get(0);
				}
			}
			if( d == null || d.isBlank()) {
				throw new SQLException("No driver set for profile.");
			}
			driver = (Driver) loader.loadClass(d).getDeclaredConstructor().newInstance();
		} catch (Throwable e) {
			exp = e;
		}

		if( driver == null ) {
			if (exp instanceof SQLException) {
				throw (SQLException) exp;
			} else {
				throw new SQLException(exp);
			}
		}


		java.util.Properties info = new java.util.Properties();
		String tmp = getUser();
		if( tmp != null ) {
			tmp = tmp.trim();
			if( tmp.isEmpty()) {
				tmp = "xxx";
			}
		} else {
			tmp = "xxx";
		}
		info.put("user", tmp);

		// some drivers throw ambiguous exceptions if the password property is absent
		tmp = password;
		if( tmp == null && passwordRef != null ) {
			try {
				tmp = PasswordStore.read(passwordRef);
			} catch (CredentialException e) {
				throw new SQLException("Can't read the saved password for profile '"+name+"': "+e.getMessage(), e);
			}
		}
		info.put("password", tmp == null ? "" : tmp);
		con = driver.connect(getUrl(), info);
		if( con == null ) {
			// a driver returns null for a URL it doesn't handle
			throw new SQLException("The selected driver does not accept the URL "+getUrl());
		}
		//con.setAutoCommit(false);
		scrollable = con.getMetaData().supportsResultSetConcurrency(ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);

	}

	private synchronized Connection getConnection() throws SQLException {
		if( isClosed()) {
			connect();
		}
		return con;
	}

	public Statement createStatement() throws SQLException {
		return getConnection().createStatement();
	}

	public Statement createStatement(int type) throws SQLException {
		return getConnection().createStatement(type, ResultSet.CONCUR_READ_ONLY);
	}

	public PreparedStatement prepareStatement(int type,String sql) throws SQLException {
		return getConnection().prepareStatement(sql,type,ResultSet.CONCUR_READ_ONLY);
	}

	public PreparedStatement prepareStatement(String sql) throws SQLException {
		return getConnection().prepareStatement(sql);
	}

	public DatabaseMetaData getMetaData() throws SQLException {
		return getConnection().getMetaData();
	}

	public synchronized void cancel() {
		final Connection mycon = con;
		con = null;
		Background.run(new Runnable() {

			@Override
			public void run() {
				try {
					mycon.close();
				} catch (Exception e) {
				}
			}
		});

	}

	public void close() {
		if( !isClosed() ) {
			cancel();
		}
	}

}
