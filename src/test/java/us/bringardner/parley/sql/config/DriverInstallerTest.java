package us.bringardner.parley.sql.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import us.bringardner.parley.files.FileSource;

public class DriverInstallerTest {

	/** SHA-256 of "abc" */
	private static final String ABC = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
	private static final URI SOMEWHERE = URI.create("http://example.invalid/d.jar");

	@Rule
	public TemporaryFolder temp = new TemporaryFolder();

	private int opened;
	private int closed;

	private DriverInstaller.Opener serving(String content) {
		return uri -> {
			opened++;
			return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)) {
				@Override
				public void close() throws IOException {
					closed++;
					super.close();
				}
			};
		};
	}

	private FileSource dir() throws IOException {
		return FileSource.of(temp.getRoot().getAbsolutePath()).getChild("drivers");
	}

	@Test
	public void savesAGoodDownloadAndDoesNotFetchItAgain() throws IOException {
		FileSource jar = DriverInstaller.download(SOMEWHERE, "d.jar", ABC, dir(), serving("abc"));
		assertEquals(3, jar.length());
		DriverInstaller.download(SOMEWHERE, "d.jar", ABC, dir(), serving("abc"));
		assertEquals(1, opened);
		assertEquals(opened, closed);
		assertEquals(1, new java.io.File(temp.getRoot(), "drivers").list().length);
	}

	@Test
	public void keepsNothingWhenTheChecksumIsWrong() throws IOException {
		try {
			DriverInstaller.download(SOMEWHERE, "d.jar", ABC, dir(), serving("tampered"));
			fail("expected an IOException");
		} catch (IOException expected) {
			assertTrue(expected.getMessage().contains("d.jar"));
		}
		assertEquals(opened, closed);
		assertEquals(0, new java.io.File(temp.getRoot(), "drivers").list().length);
	}

	@Test
	public void replacesADamagedCopy() throws IOException {
		java.io.File folder = temp.newFolder("drivers");
		java.nio.file.Files.write(new java.io.File(folder, "d.jar").toPath(), new byte[] { 1 });
		assertEquals(3, DriverInstaller.download(SOMEWHERE, "d.jar", ABC, dir(), serving("abc")).length());
		assertEquals(1, opened);
	}

	@Test
	public void registerLeavesTheUsersOwnEntryAlone() throws IOException {
		FileSource jar = DriverInstaller.download(SOMEWHERE, "d.jar", ABC, dir(), serving("abc"));
		JarFile mine = new JarFile();
		mine.setName("MySQL");
		mine.setPath(temp.newFile("mine.jar").getAbsolutePath());
		List<JarFile> jars = new ArrayList<>();
		jars.add(mine);

		JarFile added = DriverInstaller.register(jars, DriverCatalog.MYSQL, jar);
		assertEquals("MySQL " + DriverCatalog.MYSQL.getVersion(), added.getName());
		assertTrue(mine.getPath().endsWith("mine.jar"));
		assertNull(mine.getDriver());
		DriverInstaller.register(jars, DriverCatalog.MYSQL, jar);
		assertEquals(2, jars.size());
	}

	@Test
	public void registerRepairsAnEntryWhoseJarIsGone() throws IOException {
		FileSource jar = DriverInstaller.download(SOMEWHERE, "d.jar", ABC, dir(), serving("abc"));
		JarFile broken = new JarFile();
		broken.setName("PostgreSQL");
		broken.setPath(temp.getRoot().getAbsolutePath() + "/nothing.jar");
		List<JarFile> jars = new ArrayList<>();
		jars.add(broken);

		DriverInstaller.register(jars, DriverCatalog.POSTGRESQL, jar);
		assertEquals(1, jars.size());
		assertEquals(jar.getAbsolutePath(), broken.getPath());
		assertEquals("org.postgresql.Driver", broken.getDriver());
	}

	@Test
	public void catalogIsComplete() {
		for (DriverCatalog d : DriverCatalog.values()) {
			assertEquals(64, d.getSha256().length());
			assertTrue(d.getDownloadUri().toString().endsWith("/" + d.getVersion() + "/" + d.getFileName()));
			assertTrue(DriverCatalog.isUntouchedUrl(d.getSampleUrl()));
		}
		assertTrue(DriverCatalog.isUntouchedUrl("  "));
		assertFalse(DriverCatalog.isUntouchedUrl("jdbc:mysql://dbhost/sales"));
	}
}
