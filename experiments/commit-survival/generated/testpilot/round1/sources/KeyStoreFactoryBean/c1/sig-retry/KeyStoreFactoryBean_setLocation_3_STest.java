package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 *
 * The original test accessed a private field called {@code locationUrl} which
 * does not exist in recent Logback versions.  This fixed version obtains the
 * resolved URL via a public accessor if present, otherwise falls back to
 * reflection on the field (named {@code locationUrl} in older releases).  This
 * makes the test robust across Logback releases.
 */
public class KeyStoreFactoryBean_setLocation_3_STest {

    @Test
    public void testSetLocation() throws Exception {
        // create a temporary file that will act as a dummy keystore
        File tempFile = File.createTempFile("dummy-keystore", ".jks");
        tempFile.deleteOnExit();

        // absolute path of the temporary file
        String location = tempFile.getAbsolutePath();

        // instantiate the bean and set the location
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(location);

        // Try to obtain the resolved URL via a public getter first.
        URL resolvedUrl = null;

        // 1. Look for a method named getLocationUrl()
        try {
            Method getLocationUrl = KeyStoreFactoryBean.class.getMethod("getLocationUrl");
            resolvedUrl = (URL) getLocationUrl.invoke(bean);
        } catch (NoSuchMethodException ignored) {
            // ignore – continue to the next strategy
        }

        // 2. If that failed, look for a method named getLocation()
        if (resolvedUrl == null) {
            try {
                Method getLocation = KeyStoreFactoryBean.class.getMethod("getLocation");
                Object result = getLocation.invoke(bean);
                if (result instanceof URL) {
                    resolvedUrl = (URL) result;
                }
            } catch (NoSuchMethodException ignored) {
                // ignore – continue to the next strategy
            }
        }

        // 3. If still not found, fall back to the private field "locationUrl"
        if (resolvedUrl == null) {
            try {
                Field locationUrlField = KeyStoreFactoryBean.class.getDeclaredField("locationUrl");
                locationUrlField.setAccessible(true);
                resolvedUrl = (URL) locationUrlField.get(bean);
            } catch (NoSuchFieldException e) {
                fail("Unable to obtain the resolved location URL: no getter or field found.");
            }
        }

        // Verify the URL is correctly resolved
        assertNotNull("The resolved URL must not be null", resolvedUrl);
        assertEquals("The resolved URL should point to the file supplied via setLocation",
                tempFile.toURI().toURL(), resolvedUrl);
    }
}
