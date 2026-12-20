package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setLocation_3_STest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String location = "classpath:ch/qos/logback/core/net/ssl/KeyStoreFactoryBean_setLocation_3_STest.class";

        // Act
        bean.setLocation(location);

        // Assert that the raw location string is stored correctly
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        assertEquals("The location field should contain the value passed to setLocation",
                location, locationField.get(bean));

        // Assert that the resolved URL is stored correctly
        Field urlField = KeyStoreFactoryBean.class.getDeclaredField("locationUrl");
        urlField.setAccessible(true);
        URL actualUrl = (URL) urlField.get(bean);
        assertNotNull("The locationUrl field should have been resolved to a non‑null URL", actualUrl);

        // Compute the expected URL using the class loader (the same resolution logic that
        // LocationUtil would perform for a classpath: location)
        String resourcePath = "ch/qos/logback/core/net/ssl/KeyStoreFactoryBean_setLocation_3_STest.class";
        URL expectedUrl = Thread.currentThread().getContextClassLoader().getResource(resourcePath);
        assertNotNull("The expected resource URL should be obtainable from the class loader", expectedUrl);

        // Finally compare the two URLs
        assertEquals("The locationUrl field should be the URL resolved from the classpath location",
                expectedUrl, actualUrl);
    }
}
