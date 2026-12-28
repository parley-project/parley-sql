/**
 * 
 */
package us.bringardner.parley.sql.config;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * @author tony
 *
 */
public class ConfigTest {

	/**
	 * @throws java.lang.Exception
	 */
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
	}

	/**
	 * @throws java.lang.Exception
	 */
	@AfterClass
	public static void tearDownAfterClass() throws Exception {
	}

	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {
		//  Set the home dir to some temp dir.
		System.setProperty("user.home", "");
	}

	/**
	 * @throws java.lang.Exception
	 */
	@After
	public void tearDown() throws Exception {
		//  remove the temp config
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#getInstance()}.
	 */
	@Test
	public void testGetInstance() {
		fail("Not yet implemented");
		
		System.setProperty("user.home", "");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#getAutoStartProfile()}.
	 */
	@Test
	public void testGetAutoStartProfile() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#setAutoStartProfile(java.lang.String)}.
	 */
	@Test
	public void testSetAutoStartProfile() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#getExternalJars()}.
	 */
	@Test
	public void testGetExternalJars() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#setExternalJars(java.util.List)}.
	 */
	@Test
	public void testSetExternalJars() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#getPageSize()}.
	 */
	@Test
	public void testGetPageSize() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#setPageSize(int)}.
	 */
	@Test
	public void testSetPageSize() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#getProfiles()}.
	 */
	@Test
	public void testGetProfiles() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#setProfiles(java.util.List)}.
	 */
	@Test
	public void testSetProfiles() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#save()}.
	 */
	@Test
	public void testSave() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#removeProfile(java.lang.String)}.
	 */
	@Test
	public void testRemoveProfile() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#findJarByName(java.lang.String)}.
	 */
	@Test
	public void testFindJarByName() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#addOrUpdate(us.bringardner.parley.sql.config.JarFileProfile, boolean)}.
	 */
	@Test
	public void testAddOrUpdate() {
		fail("Not yet implemented");
	}

	/**
	 * Test method for {@link us.bringardner.parley.sql.config.Configuration#getProfile(java.lang.String)}.
	 */
	@Test
	public void testGetProfile() {
		fail("Not yet implemented");
	}

}
