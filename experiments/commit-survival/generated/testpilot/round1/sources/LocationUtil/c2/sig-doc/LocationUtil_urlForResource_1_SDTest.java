package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 */
public class LocationUtil_urlForResource_1_SDTest {

    @Test
    public void testUrlForResource() throws MalformedURLException, FileNotFoundException {
        // 1. Valid class‑path resource – should return a non‑null URL.
        URL classpathUrl = LocationUtil.urlForResource("java/lang/String.class");
        assertNotNull("URL for existing class‑path resource must not be null", classpathUrl);
        // The URL should contain the resource name; the exact protocol may be 'file' or 'jar'.
        assertThat(classpathUrl.toString(), Matchers.containsString("String.class"));

        // 2. Valid absolute URL string – should be returned unchanged.
        URL httpUrl = LocationUtil.urlForResource("http://example.com");
        assertNotNull("URL for a well‑formed HTTP string must not be null", httpUrl);
        assertEquals("http", httpUrl.getProtocol());

        // 3. Non‑existent class‑path resource – must throw FileNotFoundException.
        try {
            LocationUtil.urlForResource("nonexistent/resource.xyz");
            fail("Expected FileNotFoundException for a missing class‑path resource");
        } catch (FileNotFoundException expected) {
            // Expected path – test passes.
        }

        // 4. Null location – must throw NullPointerException.
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException expected) {
            // Expected path – test passes.
        }
    }
}
