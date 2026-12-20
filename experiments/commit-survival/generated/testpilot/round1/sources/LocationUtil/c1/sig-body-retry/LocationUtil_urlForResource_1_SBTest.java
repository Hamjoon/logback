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
        // 1. Null argument → NullPointerException
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            // expected
        } catch (MalformedURLException | FileNotFoundException e) {
            fail("Unexpected checked exception for null argument: " + e);
        }

        // 2. Malformed classpath URL (no path) → MalformedURLException
        try {
            LocationUtil.urlForResource("classpath:");
            fail("Expected MalformedURLException for empty classpath location");
        } catch (MalformedURLException e) {
            // expected
        } catch (FileNotFoundException e) {
            fail("Unexpected FileNotFoundException for malformed classpath location: " + e);
        }

        // 3. Non‑existent resource → FileNotFoundException
        try {
            LocationUtil.urlForResource("classpath:nonexistent.file");
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            // expected
        } catch (MalformedURLException e) {
            fail("Unexpected MalformedURLException for missing resource: " + e);
        }

        // 4. Valid classpath resource with explicit scheme
        try {
            URL url = LocationUtil.urlForResource(
                    "classpath:ch/qos/logback/core/util/LocationUtil.class");
            assertNotNull("URL should not be null for existing classpath resource", url);
            assertThat(url.toString(), Matchers.endsWith("LocationUtil.class"));
        } catch (Exception e) {
            fail("Did not expect exception for valid classpath resource: " + e);
        }

        // 5. Valid classpath resource without scheme (Loader fallback)
        try {
            URL url = LocationUtil.urlForResource(
                    "ch/qos/logback/core/util/LocationUtil.class");
            assertNotNull("URL should not be null for existing resource without scheme", url);
            assertThat(url.toString(), Matchers.endsWith("LocationUtil.class"));
        } catch (Exception e) {
            fail("Did not expect exception for valid resource without scheme: " + e);
        }
    }
}
