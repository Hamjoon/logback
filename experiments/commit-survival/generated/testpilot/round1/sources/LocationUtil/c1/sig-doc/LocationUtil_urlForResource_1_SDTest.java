package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.URL;
import java.net.MalformedURLException;
import java.io.FileNotFoundException;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 */
public class LocationUtil_urlForResource_1_SDTest {

    @Test
    public void testUrlForResource() throws Exception {
        // 1. Valid class‑path resource (the LocationUtil class itself)
        URL url = LocationUtil.urlForResource("classpath:ch/qos/logback/core/util/LocationUtil.class");
        assertNotNull("URL should not be null for an existing class‑path resource", url);
        // The URL should end with the class file name; the exact protocol (file or jar) is environment‑dependent.
        assertThat(url.toString(), Matchers.endsWith("LocationUtil.class"));

        // 2. Valid absolute URL – should be returned unchanged
        String absolute = "https://www.example.com/";
        URL absoluteUrl = LocationUtil.urlForResource(absolute);
        assertNotNull("URL should not be null for a well‑formed absolute URL", absoluteUrl);
        assertEquals("Returned URL should match the input string", absolute, absoluteUrl.toString());

        // 3. Malformed URL – expect MalformedURLException
        try {
            LocationUtil.urlForResource("http://[invalid-url]");
            fail("Expected MalformedURLException for a syntactically invalid URL");
        } catch (MalformedURLException e) {
            // expected
        }

        // 4. Non‑existent class‑path resource – expect FileNotFoundException
        try {
            LocationUtil.urlForResource("classpath:nonexistent/resource/does/not/exist.xyz");
            fail("Expected FileNotFoundException for a missing class‑path resource");
        } catch (FileNotFoundException e) {
            // expected
        }

        // 5. Null argument – expect NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for a null location argument");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
