package us.bringardner.parley.files.jdbcfile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import us.bringardner.parley.files.ConnectionSetting;
import us.bringardner.parley.files.ConnectionSettings;

/** JDBC's connection settings, described for any UI. */
public class JdbcConnectionSettingsTest {

	@Test
	public void everyPropertyIsDescribedAndThePasswordStaysSecret() {
		JdbcFileSourceFactory f = new JdbcFileSourceFactory();
		List<ConnectionSetting> settings = f.getConnectionSettings();
		for(String key : f.getConnectProperties().stringPropertyNames()) {
			ConnectionSetting s = ConnectionSettings.find(settings, key);
			assertNotNull(s, key+" isn't described");
			assertEquals(f.isSecretProperty(key), s.isSecret(), key);
		}
	}

	@Test
	public void theUrlIsNeeded() {
		JdbcFileSourceFactory f = new JdbcFileSourceFactory();
		Properties p = ConnectionSettings.initialValues(f.getConnectionSettings(), f.getConnectProperties());
		p.setProperty(JdbcFileSourceFactory.JDBC_URL, "");
		assertEquals(List.of("Database URL is required"), f.validateConnection(p));
	}

	@Test
	public void aUrlValueMayHoldAnEqualsSign() throws Exception {
		JdbcFileSourceFactory f = new JdbcFileSourceFactory();
		f.setConnectionProperties(new java.net.URL(null,
				"filesource:/?sourcetype=jdbc&url=jdbc:mysql://172.31.5.219:3306/file_source?sslMode=REQUIRED&user=parleymail&password=@file:/etc/parley/mail-db.password&group=staff&empty=&=novalue&bare",
				new us.bringardner.parley.files.filesource.Handler()));
		Properties p = f.getConnectProperties();
		assertEquals("jdbc:mysql://172.31.5.219:3306/file_source?sslMode=REQUIRED", p.getProperty(JdbcFileSourceFactory.JDBC_URL));
		assertEquals("parleymail", p.getProperty(JdbcFileSourceFactory.JDBC_USERID));
		assertEquals("@file:/etc/parley/mail-db.password", p.getProperty(JdbcFileSourceFactory.JDBC_PASSWORD));
		assertEquals("staff", p.getProperty(JdbcFileSourceFactory.JDBC_GROUP));
		// a part without a name or without a value is still left out
		assertEquals(null, p.getProperty("empty"));
		assertEquals(null, p.getProperty("bare"));
		assertEquals(null, p.getProperty(""));
	}
}
