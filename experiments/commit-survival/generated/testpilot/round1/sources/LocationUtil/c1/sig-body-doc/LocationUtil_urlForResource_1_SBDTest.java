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
        // 1. Null argument → NullPointerException with expected message
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null location");
        } catch (NullPointerException e) {
            assertEquals("location is required", e.getMessage());
        }

        // 2. Malformed classpath URL (no path after the scheme) → MalformedURLException
        try {
            LocationUtil.urlForResource("classpath:");
            fail("Expected MalformedURLException for empty classpath location");
        } catch (MalformedURLException e) {
            assertEquals("path is required", e.getMessage());
        }

        // 3. Non‑existent classpath resource → FileNotFoundException
        String missing = "nonexistent_resource_12345.xyz";
        try {
            LocationUtil.urlForResource(missing);
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            assertEquals(missing, e.getMessage());
        }

        // 4. Existing resource without scheme
        String existing = "ch/qos/logback/core/util/LocationUtil_urlForResource_1_SBDTest.class";
        URL url = LocationUtil.urlForResource(existing);
        assertNotNull("URL should not be null for existing resource", url);
        assertThat(url.toString(), Matchers.endsWith(existing));

        // 5. Existing resource with explicit classpath scheme (with leading slash)
        String classpathLocation = "classpath:/" + existing;
        URL urlCp = LocationUtil.urlForResource(classpathLocation);
        assertNotNull("URL should not be null for classpath‑scheme location", urlCp);
        assertThat(urlCp.toString(), Matchers.endsWith(existing));
    }
}
