package ch.qos.logback.core.util;

import org.junit.Test;
import java.net.URL;
import java.net.MalformedURLException;
import java.io.FileNotFoundException;

import static org.junit.Assert.*;

/**
 * Test suite for {@link LocationUtil}.
 *
 * The tests cover:
 *   • normal behaviour for absolute URLs, class‑path resources (with and without the
 *     {@code classpath:} scheme);
 *   • edge‑cases and exception handling (null, empty, malformed URLs, missing resources,
 *     missing path after the {@code classpath:} prefix).
 */
public class LocationUtilTest {

    /**
     * A well‑formed absolute URL should be returned unchanged.
     */
    @Test
    public void testUrlForResourceWithAbsoluteUrl() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL must not be null", url);
        assertEquals("Returned URL should match the input string", location, url.toString());
    }

    /**
     * A plain class‑path resource name (no scheme) must be resolved.
     * The test uses the current class file which is guaranteed to be on the class‑path.
     */
    @Test
    public void testUrlForResourceWithClasspathResourceNoScheme() throws Exception {
        // The class file of this test is on the class‑path.
        String resourceName = LocationUtil.class.getSimpleName() + ".class";
        URL url = LocationUtil.urlForResource(resourceName);
        assertNotNull("URL must not be null for existing class‑path resource", url);
        // The URL should point to a .class file and end with the resource name.
        assertTrue("URL should end with the resource name",
                url.getPath().endsWith(resourceName));
    }

    /**
     * A location that starts with the {@code classpath:} scheme should be resolved.
     */
    @Test
    public void testUrlForResourceWithClasspathScheme() throws Exception {
        // Full path to the LocationUtil class file relative to the class‑path root.
        String fullPath = "ch/qos/logback/core/util/LocationUtil.class";
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + fullPath;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL must not be null for classpath scheme location", url);
        assertTrue("URL should point to the expected class file",
                url.getPath().endsWith(fullPath));
    }

    /* ---------- Edge‑case / exception tests ---------- */

    @Test(expected = NullPointerException.class)
    public void testUrlForResourceWithNullLocation() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test(expected = FileNotFoundException.class)
    public void testUrlForResourceWithEmptyString() throws Exception {
        LocationUtil.urlForResource("");
    }

    @Test(expected = MalformedURLException.class)
    public void testUrlForResourceWithClasspathSchemeNoPath() throws Exception {
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME);
    }

    @Test(expected = MalformedURLException.class)
    public void testUrlForResourceWithMalformedUrl() throws Exception {
        // Matches the scheme pattern but is not a syntactically valid URL.
        String badUrl = "http:/badurl";
        LocationUtil.urlForResource(badUrl);
    }

    @Test(expected = FileNotFoundException.class)
    public void testUrlForResourceWithNonexistentClasspathResource() throws Exception {
        LocationUtil.urlForResource("nonexistent.resource");
    }

    @Test(expected = FileNotFoundException.class)
    public void testUrlForResourceWithInvalidNoSchemeString() throws Exception {
        // Does not match SCHEME_PATTERN and no such resource exists.
        LocationUtil.urlForResource("///invalid");
    }
}
