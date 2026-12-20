package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.MalformedURLException;
import java.io.FileNotFoundException;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocationUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>Normal behaviour for class‑path resources (with and without the {@code classpath:}
 *       scheme, with leading slash, without leading slash).</li>
 *   <li>Behaviour for plain URLs (valid and malformed).</li>
 *   <li>All documented error conditions:
 *       <ul>
 *         <li> {@code null} argument</li>
 *         <li> Empty path after {@code classpath:}</li>
 *         <li> Non‑existent class‑path resource</li>
 *         <li> Malformed URL strings</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * The tests use only the public API of {@link LocationUtil} and standard JDK classes,
 * i.e. no mocking or subclassing of library internals.
 */
public class LocationUtilTest {

    /**
     * Helper that returns a known class‑path resource name.
     * We use the {@code LocationUtil} class file itself because it is guaranteed
     * to be present in the test class‑path.
     */
    private static String existingResourcePath() {
        return LocationUtil.class.getName().replace('.', '/') + ".class";
    }

    /**
     * Helper that returns the {@link URL} of a known class‑path resource
     * using the current thread's context class‑loader.
     */
    private static URL expectedUrlFor(String path) {
        return Thread.currentThread().getContextClassLoader().getResource(path);
    }

    // -------------------------------------------------------------------------
    //  Error scenarios
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testNullLocationThrowsNullPointerException() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test(expected = MalformedURLException.class)
    public void testClasspathSchemeWithEmptyPathThrowsMalformedURLException() throws Exception {
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME);
    }

    @Test(expected = FileNotFoundException.class)
    public void testNonExistentClasspathResourceThrowsFileNotFoundException() throws Exception {
        // Choose a path that is extremely unlikely to exist.
        LocationUtil.urlForResource("this/does/not/exist/xyz.txt");
    }

    @Test(expected = MalformedURLException.class)
    public void testMalformedUrlStringThrowsMalformedURLException() throws Exception {
        // "http://" is syntactically invalid because the host part is missing.
        LocationUtil.urlForResource("http://");
    }

    // -------------------------------------------------------------------------
    //  Valid class‑path resource handling (no scheme)
    // -------------------------------------------------------------------------

    @Test
    public void testPlainResourceFound() throws Exception {
        String path = existingResourcePath();
        URL url = LocationUtil.urlForResource(path);
        assertNotNull("URL should not be null for existing resource", url);
        assertEquals("Returned URL should match ClassLoader resource URL",
                expectedUrlFor(path), url);
    }

    @Test(expected = FileNotFoundException.class)
    public void testPlainResourceNotFoundThrowsFileNotFoundException() throws Exception {
        // Resource name that does not match the SCHEME_PATTERN and is absent.
        LocationUtil.urlForResource("nonexistent/resource.txt");
    }

    // -------------------------------------------------------------------------
    //  classpath: scheme handling
    // -------------------------------------------------------------------------

    @Test
    public void testClasspathSchemeWithoutLeadingSlash() throws Exception {
        String path = existingResourcePath();
        String location = LocationUtil.CLASSPATH_SCHEME + path;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should not be null for classpath resource", url);
        assertEquals("Returned URL should match ClassLoader resource URL",
                expectedUrlFor(path), url);
    }

    @Test
    public void testClasspathSchemeWithLeadingSlash() throws Exception {
        String path = existingResourcePath();
        // Add a leading '/' which should be stripped by the method.
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + path;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should not be null for classpath resource with leading slash", url);
        assertEquals("Returned URL should match ClassLoader resource URL",
                expectedUrlFor(path), url);
    }

    // -------------------------------------------------------------------------
    //  Plain URL handling
    // -------------------------------------------------------------------------

    @Test
    public void testValidHttpUrlIsReturned() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should not be null for a well‑formed HTTP URL", url);
        assertEquals("Returned URL should be exactly the supplied string",
                new URL(location), url);
    }

    @Test
    public void testValidFileUrlIsReturned() throws Exception {
        // Use a file URL that points to an existing file (the test class file itself).
        String path = existingResourcePath();
        URL classUrl = expectedUrlFor(path);
        // Convert the class URL to a file URL (if possible)
        if ("file".equals(classUrl.getProtocol())) {
            String location = classUrl.toString();
            URL url = LocationUtil.urlForResource(location);
            assertNotNull("URL should not be null for a valid file URL", url);
            assertEquals("Returned URL should equal the supplied file URL", classUrl, url);
        } else {
            // If the runtime loads resources from a JAR, skip this test – the
            // behaviour is still covered by the class‑path tests above.
            System.out.println("Skipping testValidFileUrlIsReturned: resources are not loaded from the file system.");
        }
    }

    // -------------------------------------------------------------------------
    //  Edge case: location matches scheme pattern but is not a URL (unknown scheme)
    // -------------------------------------------------------------------------

    @Test(expected = MalformedURLException.class)
    public void testUnknownSchemeThrowsMalformedURLException() throws Exception {
        // "foobar:" matches the SCHEME_PATTERN but is not a recognised URL scheme.
        LocationUtil.urlForResource("foobar:some/path");
    }
}
