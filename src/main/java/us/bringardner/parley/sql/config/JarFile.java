package us.bringardner.parley.sql.config;

import java.io.IOException;
import java.net.URL;
import java.util.List;

import us.bringardner.parley.sql.ParleySqlClassLoader;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import us.bringardner.parley.files.FileSource;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class JarFile {

	private static final System.Logger LOG = System.getLogger(JarFile.class.getName());
	private String name;
	private String path;
	private String driver;
	private List<String> resources;
	
	
	public ParleySqlClassLoader getLoader() {
		ParleySqlClassLoader loader = new ParleySqlClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());
		if( path != null ) {
			try {
				// a class loader reads local files only
				loader.addUrl(FileSource.of(path).toFile().toURI().toURL());
			} catch (IOException | UnsupportedOperationException e) {
				LOG.log(System.Logger.Level.DEBUG, "e="+e);
			}	
		}
		if( resources != null ) {
			for (String jar : resources) {
				try {
					loader.addUrl(FileSource.of(jar).toFile().toURI().toURL());
				} catch (IOException | UnsupportedOperationException e) {
				}
			}
		}

		return loader;
	}


	public JarFile(){
		
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPath() {
		return path;
	}
	
	public void setPath(String path) {
		this.path = path;
	}
	
	public String getDriver() {
		return driver;
	}
	
	public void setDriver(String driver) {
		this.driver = driver;
	}
	
	public List<String> getResources() {
		return resources;
	}
	
	public void setResources(List<String> resources) {
		this.resources = resources;
	}

	
	
}
