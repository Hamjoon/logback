package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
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

        // the bean stores the resolved URL in a private field called "locationUrl"
        // (this is the implementation used by Logback).  Use reflection to
        // retrieve it and verify that it matches the expected URL.
        Field locationUrlField = KeyStoreFactoryBean.class.getDeclaredField("locationUrl");
        locationUrlField.setAccessible(true);
        URL resolvedUrl = (URL) locationUrlField.get(bean);

        assertNotNull("The resolved URL must not be null", resolvedUrl);
        assertEquals("The resolved URL should point to the file supplied via setLocation",
                tempFile.toURI().toURL(), resolvedUrl);
    }
}
