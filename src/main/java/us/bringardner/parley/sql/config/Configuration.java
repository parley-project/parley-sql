package us.bringardner.parley.sql.config;

import us.bringardner.parley.files.FileSourceFactory;
import java.io.InputStream;
import java.io.OutputStream;

import us.bringardner.parley.files.FileSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Configuration {

	private static Configuration global ;
	private static FileSource configFile;

	public static Configuration getInstance()  {
		if( global == null ) {
			synchronized (Configuration.class) {
				if( global == null ) {
					Configuration tmp = new Configuration();
					FileSource file = null;
					try {
						file = getConfigFile();
						if( file.exists()) {
							JAXBContext ctx = JAXBContext.newInstance(Configuration.class);
							Unmarshaller um = ctx.createUnmarshaller();
							try (InputStream in = file.getInputStream()) {
								tmp = (Configuration) um.unmarshal(in);
							}
						}
					} catch (JAXBException | IOException e) {
						// keep the unreadable file so a later save() doesn't destroy the user's profiles
						String msg = e.getMessage();
						if( file != null ) {
							try {
								FileSource bak = file.getParentFile().getChild(file.getName()+".corrupt-"+System.currentTimeMillis());
								try (InputStream in = file.getInputStream(); OutputStream out = bak.getOutputStream()) {
									in.transferTo(out);
								}
								msg += "\n\nThe unreadable file was saved as "+bak.getAbsolutePath();
							} catch (IOException e2) {
								msg += "\n\nWARNING: could not back up the unreadable file ("+e2.getMessage()+")";
							}
						}
						JOptionPane.showMessageDialog(null, msg, "Error manageing configuration", JOptionPane.ERROR_MESSAGE);
					}
					global = tmp;
				}
			}
		}

		return global;
	}



	private static FileSource getConfigFile() throws IOException {
		if( configFile == null ) {
			synchronized (Configuration.class) {
				if( configFile == null ) {
					FileSource dir = FileSource.of(System.getProperty("user.home"), ".jdbcTool");
					if(!dir.exists()) {
						dir.mkdirs();
					}
					configFile = dir.getChild("Config.xml");
				}
			}
		}

		return configFile;
	}



	private Configuration() {

	}

	private int pageSize=200; 
	/** Most rows a query may return into the paging table; 0 means no limit. */
	private int maxRows = 100000;
	private String autoStartProfile;
	private List<JarFileProfile> profiles = new ArrayList<>();
	private List<JarFile> externalJars = new ArrayList<>();
	private int maxRecent = 20;


	

	public int getMaxRecent() {
		return maxRecent;
	}



	public void setMaxRecent(int maxRecent) {
		this.maxRecent = maxRecent;
	}



	public String getAutoStartProfile() {
		return autoStartProfile;
	}

	public void setAutoStartProfile(String autoStartProfile) {
		this.autoStartProfile = autoStartProfile;
	}

	public List<JarFile> getExternalJars() {
		return externalJars;
	}

	public void setExternalJars(List<JarFile> externalJars) {
		this.externalJars = externalJars;
	}

	public int getMaxRows() {
		return maxRows;
	}

	public void setMaxRows(int maxRows) {
		this.maxRows = Math.max(0, maxRows);
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}


	public List<JarFileProfile> getProfiles() {
		return profiles;
	}


	public void setProfiles(List<JarFileProfile> profiles) {
		this.profiles = profiles;
	}

	public synchronized void save () throws IOException {
		PasswordStore.secure(profiles);
		// write a new file and swap it in, so a failure leaves the old one whole
		FileSource file = getConfigFile();
		FileSource tmp = FileSourceFactory.getDefaultFactory().createTempFile("Config", ".tmp", file.getParentFile());
		try {
			JAXBContext ctx = JAXBContext.newInstance(Configuration.class);
			Marshaller m = ctx.createMarshaller();
			// output pretty printed
			m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
			try (OutputStream out = tmp.getOutputStream()) {
				m.marshal(this, out);
			}
			if( !tmp.renameTo(file, true)) {
				throw new IOException("Can't replace "+file.getAbsolutePath());
			}
		} catch (JAXBException e) {
			throw new IOException(e);
		} finally {
			if( tmp.exists()) {
				tmp.delete();
			}
		}
		PasswordStore.removeUnused(profiles);
	}

	public static void main(String[] args) throws Exception {
		//System.getProperties().list(System.out);
		//System.exit(0);
		Configuration config = getInstance();

		display(config);
		JarFileProfile p = new JarFileProfile();
		p.setName("Test");
		p.setPassword("password");
		p.setUrl("url");
		p.setUser("user");
		p.setComment("comment");
		JarFile j = new JarFile();
		j.setDriver("driver");
		j.setName("name");
		j.setPath("path");
		List<String> resources = new ArrayList<String>();
		resources.add("res1");
		resources.add("res2");
		j.setResources(resources);
		p.setJarFilePath(j.getName());

		config.profiles.add(p);

		p = new JarFileProfile();
		p.setName("Test2");
		p.setPassword("password");
		p.setUrl("url");
		p.setUser("user");


		config.profiles.add(p);
		config.save();

	}

	private static void display(Configuration config) {
		System.out.println("config:"+config.getPageSize());
		System.out.println("config:"+config.getAutoStartProfile());
		List<JarFileProfile> p = config.getProfiles();
		System.out.println("profile size="+p.size());
		for (JarFileProfile pp : p) {
			System.out.println("profile="+pp.getName());
		}

		List<JarFile> e = config.getExternalJars();
		System.out.println("jars size="+e.size());
		for (JarFile ee : e) {
			System.out.println("profile="+ee.getName());
		}
	}



	public boolean removeProfile(String nm) {
		int pos = -1;
		for(int idx=0,sz=profiles.size(); idx < sz && pos < 0 ; idx++ ) {
			if( profiles.get(idx).getName().equals(nm)) {
				pos = idx;
			}
		}
		if( pos >=0 ) {
			profiles.remove(pos);
		}
		
		return pos >=0;
	}



	public JarFile findJarByName(String name) {
		if( name != null ) {
			List<JarFile> jars = getExternalJars();
			if( jars != null ) {
				for (JarFile jf : jars) {
					if( name.equals(jf.getName())) {
						return jf;
					}
				}
			}
		}
		return null;
	}



	public void addOrUpdate(JarFileProfile profile, boolean autoConnect) {
		String name = profile.getName();
		removeProfile(name);
		getProfiles().add(profile);
		if( autoConnect ) {
			setAutoStartProfile(name);
		} else {
			if( name.equals(getAutoStartProfile())) {
				setAutoStartProfile(null);
			}
		}
	}



	public JarFileProfile getProfile(String name) {
		for (JarFileProfile profile : getProfiles()) {
			if( profile.getName().equals(name)) {
				return profile;
			}
		}
		return null;
	}

}
