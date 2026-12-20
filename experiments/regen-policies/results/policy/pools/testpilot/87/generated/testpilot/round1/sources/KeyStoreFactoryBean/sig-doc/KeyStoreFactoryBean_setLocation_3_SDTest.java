package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setLocation_3_SDTest {

    @Test
    public void testSetLocation() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that a plain class‑path relative location is stored and
        //    resolved correctly.
        // --------------------------------------------------------------------
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        String classpathLocation = "test.keystore";               // no scheme → class‑path relative
        bean.setLocation(classpathLocation);

        // access the private 'location' field
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        assertEquals("The location string should be stored unchanged",
                classpathLocation, locationField.get(bean));

        // access the private 'url' field that holds the resolved URL
        Field urlField = KeyStoreFactoryBean.class.getDeclaredField("url");
        urlField.setAccessible(true);
        URL resolvedUrl = (URL) urlField.get(bean);
        URL expectedUrl = LocationUtil.getURL(classpathLocation);
        assertEquals("The URL should be resolved via LocationUtil", expectedUrl, resolvedUrl);

        // --------------------------------------------------------------------
        // 2. Verify that an absolute URL (with scheme) is stored and resolved
        //    without alteration.
        // --------------------------------------------------------------------
        String absoluteUrl = "https://example.com/keystore";
        bean.setLocation(absoluteUrl);

        assertEquals("The location string should be stored unchanged for an absolute URL",
                absoluteUrl, locationField.get(bean));

        URL resolvedAbsoluteUrl = (URL) urlField.get(bean);
        URL expectedAbsoluteUrl = LocationUtil.getURL(absoluteUrl);
        assertEquals("The absolute URL should be resolved via LocationUtil",
                expectedAbsoluteUrl, resolvedAbsoluteUrl);
    }
}
