package us.bringardner.parley.sql.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import us.bringardner.parley.files.FileSource;

/** Downloads a driver from the {@link DriverCatalog} and adds it to the configured drivers. */
public class DriverInstaller {

	/** Where the bytes of a download come from; tests supply their own. */
	public interface Opener {
		InputStream open(URI uri) throws IOException;
	}

	private DriverInstaller() {
	}

	public static FileSource getDriverDirectory() throws IOException {
		return FileSource.of(System.getProperty("user.home"), ".jdbcTool").getChild("drivers");
	}

	public static InputStream openUrl(URI uri) throws IOException {
		HttpURLConnection con = (HttpURLConnection) uri.toURL().openConnection();
		con.setConnectTimeout(20_000);
		con.setReadTimeout(60_000);
		int code = con.getResponseCode();
		if (code != HttpURLConnection.HTTP_OK) {
			con.disconnect();
			throw new IOException("Download failed (HTTP " + code + ") from " + uri);
		}
		return con.getInputStream();
	}

	/**
	 * Return dir/fileName, downloading it unless a good copy is already there.
	 * The file only appears under its real name once its checksum has matched.
	 */
	public static FileSource download(URI uri, String fileName, String sha256, FileSource dir, Opener opener)
			throws IOException {
		FileSource target = dir.getChild(fileName);
		if (target.exists()) {
			try (InputStream in = target.getInputStream()) {
				if (sha256.equals(copy(in, OutputStream.nullOutputStream()))) {
					return target;
				}
			}
		}
		if (!dir.exists() && !dir.mkdirs()) {
			throw new IOException("Could not create " + dir.getAbsolutePath());
		}

		FileSource part = dir.getChild(fileName + ".part-" + System.nanoTime());
		boolean done = false;
		try {
			String actual;
			try (InputStream in = opener.open(uri); OutputStream out = part.getOutputStream()) {
				actual = copy(in, out);
			}
			if (!sha256.equals(actual)) {
				throw new IOException("The downloaded file " + fileName
						+ " is damaged or is not the expected file, so it was not saved.");
			}
			if (target.exists() && !target.delete()) {
				throw new IOException("Could not replace " + target.getAbsolutePath());
			}
			if (!part.renameTo(target)) {
				throw new IOException("Could not save " + target.getAbsolutePath());
			}
			done = true;
		} finally {
			if (!done && part.exists()) {
				part.delete();
			}
		}
		return dir.getChild(fileName);
	}

	/** Copy in to out and return the SHA-256 of what was copied. */
	private static String copy(InputStream in, OutputStream out) throws IOException {
		MessageDigest digest;
		try {
			digest = MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException e) {
			throw new IOException(e);
		}
		byte[] buffer = new byte[64 * 1024];
		for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) {
			digest.update(buffer, 0, n);
			out.write(buffer, 0, n);
		}
		StringBuilder hex = new StringBuilder();
		for (byte b : digest.digest()) {
			hex.append(String.format("%02x", b & 0xff));
		}
		return hex.toString();
	}

	/**
	 * Add or update the driver entry for a downloaded jar. An entry the user set
	 * up with another jar that still exists is left alone; the new one then
	 * carries the version in its name.
	 */
	public static JarFile register(List<JarFile> jars, DriverCatalog driver, FileSource jar) throws IOException {
		String name = driver.getLabel();
		JarFile entry = find(jars, name);
		if (entry != null && !canReplace(entry, jar)) {
			name = driver.getLabel() + " " + driver.getVersion();
			entry = find(jars, name);
		}
		if (entry == null) {
			entry = new JarFile();
			entry.setName(name);
			jars.add(entry);
		}
		entry.setPath(jar.getAbsolutePath());
		entry.setDriver(driver.getDriverClass());
		entry.setResources(null);
		return entry;
	}

	private static boolean canReplace(JarFile entry, FileSource jar) throws IOException {
		String path = entry.getPath();
		if (path == null || path.trim().isEmpty() || path.equals(jar.getAbsolutePath())) {
			return true;
		}
		FileSource old = FileSource.of(path);
		// gone, or an earlier download of ours
		return !old.exists() || old.getAbsolutePath().startsWith(jar.getParentFile().getAbsolutePath());
	}

	private static JarFile find(List<JarFile> jars, String name) {
		for (JarFile j : jars) {
			if (name.equals(j.getName())) {
				return j;
			}
		}
		return null;
	}
}
