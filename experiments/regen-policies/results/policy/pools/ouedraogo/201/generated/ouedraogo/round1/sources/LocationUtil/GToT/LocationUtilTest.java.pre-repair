/**
 * Test suite for {@link ch.qos.logback.core.util.LocationUtil}.
 *
 * The tests cover:
 * 1. Extraction of the public API.
 * 2. Basic happy‑path scenarios.
 * 3. Edge cases and exception handling (null input, malformed URLs,
 *    empty class‑path specifications, missing resources, etc.).
 *
 * All tests use only the classes, constructors and methods that are visible
 * from the source code supplied (LocationUtil and the static
 * {@code Loader.getResourceBySelfClassLoader(String)} method).  No mocking
 * frameworks are employed – real class‑path resources are used instead.
 */
package ch.qos.logback.core.util;

import org.junit.Test;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test cases for {@link LocationUtil}.
 */
public class LocationUtilTest {

    // -----------------------------------------------------------------
    // 1. Public API extraction (for documentation purposes)
    // -----------------------------------------------------------------
    // public static final String SCHEME_PATTERN
    // public static final String CLASSPATH_SCHEME
    // public static URL urlForResource(String location)
    //                throws MalformedURLException,
    //                       FileNotFoundException,
    //                       NullPointerException

    // -----------------------------------------------------------------
    // 2. Helper constants
    // -----------------------------------------------------------------
    // A simple text file placed under src/test/resources (or the equivalent
    // test‑resources directory) named "test-resource.txt".  The file must be
    // present on the test class‑path for the “resource‑found” tests.
    private static final String EXISTING_RESOURCE = "test-resource.txt";

    // -----------------------------------------------------------------
    // 3. Basic (happy‑path) test cases
    // -----------------------------------------------------------------

    /**
     * A plain class‑path location (no scheme) that exists.
     */
    @Test
    public void urlForResource_plainClasspathResource_exists() throws Exception {
        URL url = LocationUtil.urlForResource(EXISTING_RESOURCE);
        assertNotNull("URL should not be null for an existing class‑path resource", url);
        assertEquals("URL must refer to the same resource as ClassLoader#getResource",
                getClassLoaderResource(EXISTING_RESOURCE), url);
    }

    /**
     * A plain class‑path location that does **not** exist – expect
     * {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void urlForResource_plainClasspathResource_missing() throws Exception {
        LocationUtil.urlForResource("non‑existent‑resource.xyz");
    }

    /**
     * A location that starts with the explicit {@code classpath:} scheme,
     * without a leading slash, and the resource exists.
     */
    @Test
    public void urlForResource_classpathScheme_noLeadingSlash_exists() throws Exception {
        String location = LocationUtil.CLASSPATH_SCHEME + EXISTING_RESOURCE;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals(getClassLoaderResource(EXISTING_RESOURCE), url);
    }

    /**
     * A location that starts with the explicit {@code classpath:} scheme,
     * with a leading slash – the slash must be stripped before lookup.
     */
    @Test
    public void urlForResource_classpathScheme_withLeadingSlash_exists() throws Exception {
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + EXISTING_RESOURCE;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals(getClassLoaderResource(EXISTING_RESOURCE), url);
    }

    /**
     * A valid absolute URL – the method should simply return a {@link URL}
     * instance created by the JDK.
     */
    @Test
    public void urlForResource_absoluteUrl_valid() throws Exception {
        String location = "https://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals("https", url.getProtocol());
        assertEquals("www.example.com", url.getHost());
    }

    // -----------------------------------------------------------------
    // 4. Edge‑case & exception tests
    // -----------------------------------------------------------------

    /**
     * Passing {@code null} must raise {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    /**
     * Empty string (matches the scheme pattern? – no) – treated as a class‑path
     * resource which cannot be found → {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void urlForResource_emptyString_throwsFileNotFound() throws Exception {
        LocationUtil.urlForResource("");
    }

    /**
     * {@code classpath:} with no path component – should raise
     * {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathScheme_emptyPath_throwsMalformed() throws Exception {
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME);
    }

    /**
     * {@code classpath:/} – after stripping the leading slash the path becomes
     * empty, therefore a {@link MalformedURLException} is expected.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathScheme_onlySlash_throwsMalformed() throws Exception {
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/");
    }

    /**
     * {@code classpath:} pointing to a non‑existent resource must result in
     * {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void urlForResource_classpathScheme_missingResource_throwsFileNotFound() throws Exception {
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "does-not-exist.txt");
    }

    /**
     * A syntactically valid URL that is malformed according to the JDK
     * parser (e.g., missing host) – should propagate {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_malformedUrl_throwsMalformed() throws Exception {
        // "http://" is syntactically a scheme but lacks a host – JDK URL ctor fails.
        LocationUtil.urlForResource("http://");
    }

    /**
     * A string that looks like a scheme but is not a supported URL (e.g.,
     * "myproto:some/path") – the JDK URL constructor will throw
     * {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_unknownScheme_throwsMalformed() throws Exception {
        LocationUtil.urlForResource("myproto:some/path");
    }

    // -----------------------------------------------------------------
    // 5. Utility method used by several tests
    // -----------------------------------------------------------------
    /**
     * Retrieves the URL that the system class loader resolves for a given
     * resource name.  Used to compare the result of {@code LocationUtil}
     * with the expected value.
     */
    private static URL getClassLoaderResource(String name) {
        return Thread.currentThread().getContextClassLoader().getResource(name);
    }
}
