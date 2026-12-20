/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.util.LocationUtil}.
 *
 * The tests cover:
 *   1. Normal usage for class‑path resources (with and without the {@code classpath:}
 *      scheme, with/without a leading slash).
 *   2. Normal usage for regular URLs.
 *   3. Validation of error handling:
 *        • null location → {@link NullPointerException}
 *        • empty class‑path path → {@link MalformedURLException}
 *        • malformed URL strings → {@link MalformedURLException}
 *        • non‑existent class‑path resources → {@link FileNotFoundException}
 *
 * No external mocking frameworks are used – the tests rely on real class‑path
 * resources that are guaranteed to exist (the {@code LocationUtil.class} file
 * itself) and on the actual {@code Loader} implementation shipped with the
 * library.
 */
package ch.qos.logback.core.util;

import org.junit.Test;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

public class LocationUtilTest {

    /**
     * Helper that returns the URL of {@code LocationUtil.class} as loaded by the
     * current class loader. This resource is guaranteed to exist inside the test
     * class‑path.
     */
    private static URL getLocationUtilClassUrl() {
        String path = LocationUtil.class.getName().replace('.', '/') + ".class";
        return LocationUtil.class.getClassLoader().getResource(path);
    }

    // -------------------------------------------------------------------------
    // 1. Basic happy‑path tests
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_classpathResource_withoutScheme() throws Exception {
        // resource name without any URL scheme
        String location = "ch/qos/logback/core/util/LocationUtil.class";

        URL expected = getLocationUtilClassUrl();
        URL actual   = LocationUtil.urlForResource(location);

        assertNotNull("URL must not be null", actual);
        // The URLs should point to the same underlying resource
        assertEquals("URL should match the class‑path resource", expected, actual);
    }

    @Test
    public void urlForResource_classpathResource_withScheme_noLeadingSlash() throws Exception {
        // using the explicit classpath scheme, no leading slash
        String location = "classpath:ch/qos/logback/core/util/LocationUtil.class";

        URL expected = getLocationUtilClassUrl();
        URL actual   = LocationUtil.urlForResource(location);

        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void urlForResource_classpathResource_withScheme_andLeadingSlash() throws Exception {
        // using the explicit classpath scheme, with a leading slash (should be trimmed)
        String location = "classpath:/ch/qos/logback/core/util/LocationUtil.class";

        URL expected = getLocationUtilClassUrl();
        URL actual   = LocationUtil.urlForResource(location);

        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void urlForResource_validUrl() throws Exception {
        // a well‑formed absolute URL – the method should just return a new URL instance
        String location = "http://www.example.com/";

        URL actual = LocationUtil.urlForResource(location);

        assertNotNull(actual);
        assertEquals(new URL(location), actual);
    }

    // -------------------------------------------------------------------------
    // 2. Exception / edge‑case tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test
    public void urlForResource_emptyClasspathPath_throwsMalformedURLException() {
        // Both "classpath:" and "classpath:/" are illegal – the method must reject them
        String[] badLocations = {"classpath:", "classpath:/"};

        for (String loc : badLocations) {
            try {
                LocationUtil.urlForResource(loc);
                fail("Expected MalformedURLException for location: " + loc);
            } catch (MalformedURLException e) {
                // expected – verify message contains hint about missing path
                assertTrue(e.getMessage().contains("path is required"));
            } catch (Exception e) {
                fail("Unexpected exception type: " + e);
            }
        }
    }

    @Test
    public void urlForResource_malformedUrl_throwsMalformedURLException() {
        // URL syntax is incorrect – new URL(...) will throw MalformedURLException
        String location = "http:/bad_url";

        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException for malformed URL");
        } catch (MalformedURLException e) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void urlForResource_nonExistentClasspathResource_throwsFileNotFoundException() {
        // Resource that does not exist on the class‑path
        String location = "nonexistent_file_12345.txt";

        try {
            LocationUtil.urlForResource(location);
            fail("Expected FileNotFoundException for missing class‑path resource");
        } catch (FileNotFoundException e) {
            // expected – the message should contain the original location string
            assertTrue(e.getMessage().contains(location));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void urlForResource_nonExistentClasspathResource_withScheme_throwsFileNotFoundException() {
        // Same as above but using the explicit classpath scheme
        String location = "classpath:nonexistent_file_12345.txt";

        try {
            LocationUtil.urlForResource(location);
            fail("Expected FileNotFoundException for missing class‑path resource with scheme");
        } catch (FileNotFoundException e) {
            assertTrue(e.getMessage().contains(location));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
