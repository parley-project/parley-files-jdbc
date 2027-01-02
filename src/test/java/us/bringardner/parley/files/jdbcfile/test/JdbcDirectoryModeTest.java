package us.bringardner.parley.files.jdbcfile.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import us.bringardner.parley.files.FileSource;
import us.bringardner.parley.files.jdbcfile.JdbcFileSourceFactory;

/** A new directory is rwxr-xr-x (755) and a new file keeps the schema's default bits. */
public class JdbcDirectoryModeTest {

	@BeforeAll
	public static void setUp() throws Exception {
		JdbcTestServer.setUp(9059);
	}

	@AfterAll
	static void tearDown() throws Exception {
		JdbcTestServer.tearDown();
	}

	private static String mode(FileSource f) throws Exception {
		return (f.canOwnerRead() ? "r" : "-") + (f.canOwnerWrite() ? "w" : "-") + (f.canOwnerExecute() ? "x" : "-")
				+ (f.canGroupRead() ? "r" : "-") + (f.canGroupWrite() ? "w" : "-") + (f.canGroupExecute() ? "x" : "-")
				+ (f.canOtherRead() ? "r" : "-") + (f.canOtherWrite() ? "w" : "-") + (f.canOtherExecute() ? "x" : "-");
	}

	@Test
	void aNewDirectoryCanBeSearchedByEveryone() throws Exception {
		JdbcFileSourceFactory f = JdbcTestServer.factory();
		assertTrue(f.createFileSource("/dirmode/a/b").mkdirs());
		assertEquals("rwxr-xr-x", mode(f.createFileSource("/dirmode")));
		assertEquals("rwxr-xr-x", mode(f.createFileSource("/dirmode/a/b")));

		FileSource file = f.createFileSource("/dirmode/a/b/c.txt");
		assertTrue(file.createNewFile());
		// (what Hsqldb.ddl, the tests' schema, gives a file)
		assertEquals("rw-rwxr--", mode(file));
	}
}
