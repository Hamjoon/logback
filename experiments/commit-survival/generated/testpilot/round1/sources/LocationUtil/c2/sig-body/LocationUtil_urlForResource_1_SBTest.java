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
 * All scenarios are exercised inside a single @Test method as required.
 */
public class LocationUtil_urlForResource_1_SBTest {

    @Test
    public void testUrlForResource() {
        // 1. Null location should raise NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            assertEquals("location is required", e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type for null location: " + e);
        }

        // 2. Classpath scheme without a path should raise MalformedURLException
        try {
            LocationUtil.urlForResource("classpath:");
            fail("Expected MalformedURLException for empty classpath location");
        } catch (MalformedURLException e) {
            assertEquals("path is required", e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type for empty classpath location: " + e);
        }

        // 3. Non‑existent resource should raise FileNotFoundException
        try {
            LocationUtil.urlForResource("nonexistent.resource.that.does.not.exist");
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            assertEquals("nonexistent.resource.that.does.not.exist", e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type for missing resource: " + e);
        }

        // 4. Valid classpath resource should return a non‑null URL
        // Use the LocationUtil class file itself as a known resource.
        String validLocation = "classpath:ch/qos/logback/core/util/LocationUtil.class";
        try {
            URL url = LocationUtil.urlForResource(validLocation);
            assertNotNull("URL should not be null for a valid classpath resource", url);
            // The URL should point to a .class file and end with the expected path
            assertThat(url.toString(), Matchers.endsWith("/ch/qos/logback/core/util/LocationUtil.class"));
        } catch (Exception e) {
            fail("Did not expect an exception for a valid classpath resource: " + e);
        }
    }
}
