package us.bringardner.parley.sql;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.sql.Driver;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ParleySqlClassLoader extends URLClassLoader {

	private static final System.Logger LOG = System.getLogger(ParleySqlClassLoader.class.getName());

	public void addUrl(URL url) {
		this.addURL(url);
	}
	
	private static final String DRIVER_SERVICE = "META-INF/services/java.sql.Driver";

	/**
	 * Find the JDBC driver classes in the jars on this loader.  Jars that declare their
	 * drivers in META-INF/services are read directly (no classes are loaded).  Only if no jar
	 * declares one do we fall back to loading every class in the jars to look for Driver
	 * implementations, which is slow and runs static initializers.
	 */
	public List<String> findDrivers() {

		List<String> ret = new ArrayList<>();
		URL[] urls = getURLs();
		if( urls == null ) {
			return ret;
		}

		for (URL url : urls) {
			try {
				readServices(url, ret);
			} catch (IOException e) {
				LOG.log(System.Logger.Level.WARNING, "Can't read "+url+": "+e);
			}
		}

		if( ret.isEmpty() ) {
			for (URL url : urls) {
				try {
					parseJar(url,ret);
				} catch (IOException e) {
					LOG.log(System.Logger.Level.WARNING, "Can't scan "+url+": "+e);
				}
			}
		}

		return ret;
	}

	private static File toFile(URL url) {
		try {
			return new File(url.toURI());
		} catch (Exception e) {
			return new File(url.getFile());
		}
	}

	private void readServices(URL url, List<String> ret) throws IOException {
		try (ZipFile file = new ZipFile(toFile(url))) {
			ZipEntry ze = file.getEntry(DRIVER_SERVICE);
			if( ze == null ) {
				return;
			}
			try (BufferedReader in = new BufferedReader(new InputStreamReader(file.getInputStream(ze), StandardCharsets.UTF_8))) {
				String line;
				while( (line = in.readLine()) != null ) {
					int idx = line.indexOf('#');
					if( idx >= 0 ) {
						line = line.substring(0, idx);
					}
					line = line.trim();
					if( !line.isEmpty() && !ret.contains(line) ) {
						ret.add(line);
					}
				}
			}
		}
	}


	private void parseJar(URL url, List<String> ret) throws IOException {
		ZipFile file = new ZipFile(toFile(url));
		try {
			Enumeration<? extends ZipEntry> i = file.entries();
			while( i.hasMoreElements()) {
				ZipEntry ze = i.nextElement();
				String nm = ze.getName().replace('/', '.');
				if( ze.getName().endsWith(".class") ) {
					nm = nm.substring(0, nm.length()-6);
					//System.out.println("class name="+nm);
					try {
						Class<?> cls = loadClass(nm);
						//System.out.println("Got class for "+nm);
						Class<?>[] in = cls.getInterfaces();
						for (Class<?> class1 : in) {
							if( class1 == Driver.class) {
								if( !ret.contains(nm) ) {
									ret.add(nm);
								}
							}
						}
					} catch (Throwable e) {
						// TODO Auto-generated catch block
						//e.printStackTrace();
					}
				}
			}

			//System.out.println("Parse url file = "+url.getFile());
		} finally {
			file.close();
		}
	}


	public ParleySqlClassLoader(URL[] urls, ClassLoader parent) {
		super(urls, parent);
	}

	
	
}
