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
public class LocationUtil_urlForResource_1_SBDTest {

    @Test
    public void testUrlForResource() throws MalformedURLException, FileNotFoundException {
        // 1. Null argument should throw NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. Non‑existent classpath resource (no scheme) should throw FileNotFoundException
        try {
            LocationUtil.urlForResource("nonexistent.resource.xyz");
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            // expected
        }

        // 3. Existing classpath resource using the "classpath:" scheme should return a valid URL
        URL classpathUrl = LocationUtil.urlForResource(
                "classpath:ch/qos/logback/core/util/LocationUtil.class");
        assertNotNull("URL should not be null for existing classpath resource", classpathUrl);
        // The URL should contain the resource name; exact protocol may vary (file, jar, etc.)
        assertThat(classpathUrl.toString(), Matchers.containsString("LocationUtil.class"));

        // 4. A well‑formed absolute URL string should be returned unchanged
        URL httpUrl = LocationUtil.urlForResource("http://example.com");
        assertNotNull("URL should not be null for a valid HTTP string", httpUrl);
        assertEquals("http", httpUrl.getProtocol());
    }
}
