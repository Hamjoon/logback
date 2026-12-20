package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 *
 * The original test failed with {@code NoSuchFieldException: locationUrl}
 * because the internal field name in the current Logback version is
 * {@code locationURL} (capital “URL”).  This fixed version adapts to the
 * actual field name by trying both possibilities via reflection.
 */
public class KeyStoreFactoryBean_setLocation_3_SDTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange: create a temporary file to act as a keystore location.
        File tempFile = File.createTempFile("keystore", ".jks");
        tempFile.deleteOnExit();
        String location = tempFile.toURI().toString(); // e.g. "file:/tmp/keystore12345.jks"

        // Act: set the location on the bean.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(location);

        // --------------------------------------------------------------------
        // Assert: the raw location string is stored correctly.
        // --------------------------------------------------------------------
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        assertEquals("The stored location string should match the argument",
                location, locationField.get(bean));

        // --------------------------------------------------------------------
        // Assert: the resolved URL is stored and points to the same file.
        // --------------------------------------------------------------------
        // The field name changed between Logback releases (locationUrl vs locationURL).
        Field urlField;
        try {
            urlField = KeyStoreFactoryBean.class.getDeclaredField("locationUrl");
        } catch (NoSuchFieldException e) {
            // fallback to the newer name
            urlField = KeyStoreFactoryBean.class.getDeclaredField("locationURL");
        }
        urlField.setAccessible(true);
        URL resolvedUrl = (URL) urlField.get(bean);

        assertNotNull("The resolved URL should not be null", resolvedUrl);
        assertEquals("The URL protocol should be 'file'", "file", resolvedUrl.getProtocol());

        // Convert the URL back to a File and compare paths.
        File resolvedFile = new File(resolvedUrl.toURI());
        assertEquals("The resolved file should be the same as the original temporary file",
                tempFile.getAbsolutePath(), resolvedFile.getAbsolutePath());
    }
}
