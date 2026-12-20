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
    public void testUrlForResource() throws Exception {
        // 1. Valid class‑path resource – should return a non‑null URL containing the resource name.
        URL classpathUrl = LocationUtil.urlForResource("ch/qos/logback/core/util/LocationUtil.class");
        assertNotNull("URL for existing class‑path resource must not be null", classpathUrl);
        assertThat("URL should point to the LocationUtil class file",
                classpathUrl.toString(), Matchers.containsString("LocationUtil.class"));

        // 2. Malformed URL – should throw MalformedURLException.
        try {
            LocationUtil.urlForResource("http://[invalid-url]");
            fail("Expected MalformedURLException for malformed URL string");
        } catch (MalformedURLException expected) {
            // expected path
        }

        // 3. Non‑existent class‑path resource – should throw FileNotFoundException.
        try {
            LocationUtil.urlForResource("nonexistent/resource/doesnotexist.txt");
            fail("Expected FileNotFoundException for missing class‑path resource");
        } catch (FileNotFoundException expected) {
            // expected path
        }

        // 4. Null argument – should throw NullPointerException.
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location argument");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
