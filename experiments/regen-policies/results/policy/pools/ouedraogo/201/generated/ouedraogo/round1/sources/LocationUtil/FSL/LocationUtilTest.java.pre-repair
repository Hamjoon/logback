package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.io.FileNotFoundException;

/**
 * Test suite for {@link LocationUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null argument handling</li>
 *   <li>Plain class‑path resource lookup (no scheme)</li>
 *   <li>Classpath scheme handling (with and without a leading slash)</li>
 *   <li>Malformed classpath scheme (empty path)</li>
 *   <li>Standard URL handling (http, file)</li>
 *   <li>Malformed URL handling</li>
 *   <li>Behaviour when a class‑path resource cannot be found</li>
 * </ul>
 *
 * The tests use real resources that are guaranteed to be present on the test
 * class‑path (the test class itself). No mocking frameworks are used, as required.
 */
public class LocationUtilTest {

    /**
     * Helper that returns the class‑path location of this test class.
     * The returned string does NOT contain any scheme prefix.
     */
    private String getSelfResourcePath() {
        // The resource name is the fully‑qualified class name with '/' separators and the .class suffix.
        return this.getClass().getName().replace('.', '/') + ".class";
    }

    @Test(expected = NullPointerException.class)
    public void testUrlForResource_NullLocation_ThrowsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test
    public void testUrlForResource_PlainClasspathResource_Found() throws Exception {
        String path = getSelfResourcePath(); // e.g. "ch/qos/logback/core/util/LocationUtilTest.class"
        URL url = LocationUtil.urlForResource(path);
        assertNotNull("URL should not be null for an existing class‑path resource", url);
        // Verify that the URL points to a .class file and ends with the expected path.
        assertTrue("URL should end with the resource path", url.toExternalForm().endsWith(path));
    }

    @Test
    public void testUrlForResource_PlainClasspathResource_NotFound() {
        String nonExisting = "this/does/not/exist/ObviouslyNotThere.txt";
        try {
            LocationUtil.urlForResource(nonExisting);
            fail("Expected FileNotFoundException for a non‑existent class‑path resource");
        } catch (FileNotFoundException e) {
            assertEquals(nonExisting, e.getMessage());
        } catch (Exception e) {
            fail("Expected FileNotFoundException but got: " + e);
        }
    }

    @Test
    public void testUrlForResource_ClasspathScheme_WithoutLeadingSlash_Found() throws Exception {
        String path = getSelfResourcePath();
        String location = LocationUtil.CLASSPATH_SCHEME + path; // "classpath:ch/qos/.../LocationUtilTest.class"
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertTrue(url.toExternalForm().endsWith(path));
    }

    @Test
    public void testUrlForResource_ClasspathScheme_WithLeadingSlash_Found() throws Exception {
        String path = getSelfResourcePath();
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + path; // leading slash should be stripped
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertTrue(url.toExternalForm().endsWith(path));
    }

    @Test
    public void testUrlForResource_ClasspathScheme_EmptyPath_ThrowsMalformed() {
        String location = LocationUtil.CLASSPATH_SCHEME; // "classpath:"
        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException for empty classpath path");
        } catch (MalformedURLException e) {
            assertEquals("path is required", e.getMessage());
        } catch (Exception e) {
            fail("Expected MalformedURLException but got: " + e);
        }
    }

    @Test
    public void testUrlForResource_ClasspathScheme_SlashOnly_ThrowsMalformed() {
        String location = LocationUtil.CLASSPATH_SCHEME + "/"; // "classpath:/"
        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException for classpath path consisting of only '/'");
        } catch (MalformedURLException e) {
            assertEquals("path is required", e.getMessage());
        } catch (Exception e) {
            fail("Expected MalformedURLException but got: " + e);
        }
    }

    @Test
    public void testUrlForResource_HttpUrl_ReturnsUrl() throws Exception {
        String httpLocation = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(httpLocation);
        assertNotNull(url);
        assertEquals(httpLocation, url.toExternalForm());
    }

    @Test
    public void testUrlForResource_FileUrl_Valid() throws Exception {
        // Use a file URL that points to the compiled class file of this test.
        String path = getSelfResourcePath();
        URL classUrl = this.getClass().getClassLoader().getResource(path);
        assertNotNull("Test class must be on the class‑path", classUrl);
        // Convert the class URL to a file URL (its protocol may already be 'file')
        String fileUrlString = classUrl.toURI().toString();
        URL url = LocationUtil.urlForResource(fileUrlString);
        assertNotNull(url);
        assertEquals(fileUrlString, url.toExternalForm());
    }

    @Test
    public void testUrlForResource_MalformedUrl_ThrowsMalformed() {
        String badUrl = "http://";
        try {
            LocationUtil.urlForResource(badUrl);
            fail("Expected MalformedURLException for a syntactically invalid URL");
        } catch (MalformedURLException e) {
            // The message is provided by java.net.URL, we just verify the exception type.
        } catch (Exception e) {
            fail("Expected MalformedURLException but got: " + e);
        }
    }

    @Test
    public void testUrlForResource_SchemePatternButNonUrl_ThrowsMalformed() {
        // This string matches the SCHEME_PATTERN (starts with 'foo:'), but is not a valid URL.
        String bogus = "foo:bar";
        try {
            LocationUtil.urlForResource(bogus);
            fail("Expected MalformedURLException for an unrecognised scheme");
        } catch (MalformedURLException e) {
            // Expected
        } catch (Exception e) {
            fail("Expected MalformedURLException but got: " + e);
        }
    }
}
