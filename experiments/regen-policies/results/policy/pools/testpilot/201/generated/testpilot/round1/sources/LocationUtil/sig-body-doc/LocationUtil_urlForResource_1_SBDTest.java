package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;
import java.io.FileNotFoundException;

public class LocationUtil_urlForResource_1_SBDTest {

    @Test
    public void testUrlForResource() throws Exception {
        // 1. Null argument should throw NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. Non‑existent resource without a scheme should throw FileNotFoundException
        try {
            LocationUtil.urlForResource("nonexistent.resource");
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            // expected
        }

        // 3. Classpath scheme with an empty path should throw MalformedURLException
        try {
            LocationUtil.urlForResource("classpath:");
            fail("Expected MalformedURLException for empty classpath location");
        } catch (MalformedURLException e) {
            // expected
        }

        // 4. Valid classpath resource should return a non‑null URL
        String resourcePath = "ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource("classpath:" + resourcePath);
        assertNotNull("URL should not be null for an existing classpath resource", url);
        // The URL should end with the resource path (allowing for jar:file:… URLs)
        assertThat(url.toString(), org.hamcrest.Matchers.endsWith(resourcePath));
    }
}
