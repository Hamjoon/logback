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
    public void testUrlForResource() throws Exception {
        // 1. Null argument should raise NPE
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException ignored) {
            // expected
        }

        // 2. Existing class‑path resource (the test class itself) should be found
        String selfClassPath = "classpath:ch/qos/logback/core/util/LocationUtil_urlForResource_1_SBDTest.class";
        URL classPathUrl = LocationUtil.urlForResource(selfClassPath);
        assertNotNull("URL for existing class‑path resource must not be null", classPathUrl);
        assertThat(classPathUrl.toString(),
                Matchers.endsWith("LocationUtil_urlForResource_1_SBDTest.class"));

        // 3. Non‑existent class‑path resource should raise FileNotFoundException
        try {
            LocationUtil.urlForResource("classpath:nonexistent/resource.txt");
            fail("Expected FileNotFoundException for missing class‑path resource");
        } catch (FileNotFoundException ignored) {
            // expected
        }

        // 4. Malformed URL (scheme present but not a valid URL) should raise MalformedURLException
        try {
            LocationUtil.urlForResource("invalidscheme:");
            fail("Expected MalformedURLException for malformed URL");
        } catch (MalformedURLException ignored) {
            // expected
        }

        // 5. Well‑formed absolute URL should be returned unchanged
        String absoluteUrl = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(absoluteUrl);
        assertNotNull("URL for a valid absolute location must not be null", url);
        assertEquals("Returned URL should match the input string", absoluteUrl, url.toString());
    }
}
