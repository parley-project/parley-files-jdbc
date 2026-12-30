package us.bringardner.parley.files.jdbcfile.test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import us.bringardner.parley.files.FileSource;
import us.bringardner.parley.files.jdbcfile.JdbcFileSourceFactory;

/** Asking a store that is not connected how far its locks reach connects it first. */
public class JdbcLockScopeConnectTest {

	private static JdbcFileSourceFactory factory;

	@BeforeAll
	public static void setUp() throws Exception {
		factory = JdbcTestServer.setUp(9018);
	}

	@AfterAll
	public static void tearDown() throws Exception {
		JdbcTestServer.tearDown();
	}

	@Test
	public void testLockScopeConnects() throws Exception {
		FileSource file = factory.createFileSource("/lockscope");
		factory.disConnect();
		assertFalse(factory.isConnected());
		file.getCapabilities();
		assertTrue(factory.isConnected(), "asking how far the locks reach connects");
	}
}
