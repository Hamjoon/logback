package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 */
public class KeyStoreFactoryBean_setLocation_3_SDTest {

    @Test
    public void testSetLocation() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create the bean and obtain the private field that stores the
        // resolved URL.  The field name in the current Logback implementation is
        // "locationUrl".  If the implementation changes, the test will fail,
        // signalling that the contract of setLocation has been altered.
        // --------------------------------------------------------------------
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        Field locationUrlField = KeyStoreFactoryBean.class.getDeclaredField("locationUrl");
        locationUrlField.setAccessible(true);

        // --------------------------------------------------------------------
        // Act & Assert – relative class‑path location.
        // The location string is not prefixed with a scheme, therefore
        // LocationUtil treats it as a class‑path resource.
        // --------------------------------------------------------------------
        String relativePath = "ch/qos/logback/core/net/ssl/KeyStoreFactoryBean_setLocation_3_SDTest.class";
        bean.setLocation(relativePath);

        URL resolvedUrl = (URL) locationUrlField.get(bean);
        // LocationUtil does not expose a getURL(String) method in the version
        // used for this test, so we resolve the expected URL ourselves via the
        // context class loader (which is what LocationUtil does internally).
        URL expectedUrl = Thread.currentThread()
                               .getContextClassLoader()
                               .getResource(relativePath);
        assertEquals("The URL resolved from a relative class‑path location is incorrect.",
                     expectedUrl, resolvedUrl);

        // --------------------------------------------------------------------
        // Act & Assert – absolute URL location.
        // When the location string starts with a scheme (e.g., "file:"), the
        // string is used as‑is.
        // --------------------------------------------------------------------
        String absoluteUrlString = "file:/tmp/doesnotexist";
        bean.setLocation(absoluteUrlString);

        URL resolvedAbsoluteUrl = (URL) locationUrlField.get(bean);
        URL expectedAbsoluteUrl = new URL(absoluteUrlString);
        assertEquals("The URL resolved from an absolute location string is incorrect.",
                     expectedAbsoluteUrl, resolvedAbsoluteUrl);
    }
}
