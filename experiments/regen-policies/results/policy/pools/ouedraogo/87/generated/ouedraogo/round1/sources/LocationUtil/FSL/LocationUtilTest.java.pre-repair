package ch.qos.logback.core.util;

import org.junit.Test;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link LocationUtil#urlForResource(String)}.
 *
 * The tests cover all logical branches:
 * <ul>
 *   <li>Null argument → {@link NullPointerException}</li>
 *   <li>Non‑URL strings (no scheme) → class‑loader lookup</li>
 *   <li>Classpath scheme with and without leading slash</li>
 *   <li>Classpath scheme with empty path → {@link MalformedURLException}</li>
 *   <li>Valid absolute URLs (http, file)</li>
 *   <li>Malformed URLs → {@link MalformedURLException}</li>
 *   <li>Missing resources → {@link FileNotFoundException}</li>
 * </ul>
 *
 * Resources used in the tests are actual class‑path entries that exist
 * in the test execution environment (the {@code LocationUtil} class file
 * itself). No mocking is performed; the real {@code Loader} implementation
 * is exercised.
 */
public class LocationUtilTest {

    // -------------------------------------------------------------------------
    // Helper constants
    // -------------------------------------------------------------------------

    /** Fully‑qualified resource name of this test class (exists on classpath). */
    private static final String THIS_CLASS_RESOURCE = "ch/qos/logback/core/util/LocationUtil.class";

    /** Same resource expressed with the classpath scheme. */
    private static final String CLASSPATH_THIS_CLASS = "classpath:" + THIS_CLASS_RESOURCE;

    /** Same resource expressed with a leading slash after the scheme (should be trimmed). */
    private static final String CLASSPATH_THIS_CLASS_SLASH = "classpath:/" + THIS_CLASS_RESOURCE;

    // -------------------------------------------------------------------------
    // 1. Argument validation
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    // -------------------------------------------------------------------------
    // 2. Non‑scheme strings – loader lookup
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_withoutScheme_findsResourceViaLoader() throws Exception {
        // The class file is guaranteed to be on the same class‑path as the test.
        URL url = LocationUtil.urlForResource(THIS_CLASS_RESOURCE);
        assertNotNull("URL should not be null for an existing class‑path resource", url);
        // Verify that the URL points to a .class file (ends with .class)
        assertTrue("URL should end with .class", url.toString().endsWith(".class"));
    }

    @Test
    public void urlForResource_withoutScheme_missingResource_throwsFileNotFound() {
        String missing = "nonexistent_resource_12345.xyz";
        try {
            LocationUtil.urlForResource(missing);
            fail("Expected FileNotFoundException for missing resource");
        } catch (FileNotFoundException e) {
            assertEquals("Exception message should contain the location",
                    missing, e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 3. Classpath scheme – normal usage
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_classpathScheme_findsResource() throws Exception {
        URL url = LocationUtil.urlForResource(CLASSPATH_THIS_CLASS);
        assertNotNull(url);
        assertTrue(url.toString().endsWith(".class"));
    }

    @Test
    public void urlForResource_classpathScheme_withLeadingSlash_isTrimmed() throws Exception {
        URL url = LocationUtil.urlForResource(CLASSPATH_THIS_CLASS_SLASH);
        assertNotNull(url);
        assertTrue(url.toString().endsWith(".class"));
    }

    @Test
    public void urlForResource_classpathScheme_missingResource_throwsFileNotFound() {
        String missing = "classpath:nonexistent_resource_98765.xyz";
        try {
            LocationUtil.urlForResource(missing);
            fail("Expected FileNotFoundException for missing classpath resource");
        } catch (FileNotFoundException e) {
            assertEquals(missing, e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathScheme_emptyPath_throwsMalformed() throws Exception {
        // "classpath:" with no path – triggers the explicit check in the code.
        LocationUtil.urlForResource("classpath:");
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathScheme_onlySlash_throwsMalformed() throws Exception {
        // "classpath:/" becomes empty after the leading slash is stripped.
        LocationUtil.urlForResource("classpath:/");
    }

    // -------------------------------------------------------------------------
    // 4. Valid absolute URLs
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_validHttpUrl_returnsUrl() throws Exception {
        String httpUrl = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(httpUrl);
        assertEquals(new URL(httpUrl), url);
    }

    @Test
    public void urlForResource_validFileUrl_returnsUrl() throws Exception {
        // Use a file URL that points to an existing file – the current class file.
        URL classUrl = this.getClass().getResource("/" + THIS_CLASS_RESOURCE);
        assertNotNull("Test environment must provide the class file as a resource", classUrl);
        // Convert to a file URL string.
        String fileUrl = classUrl.toString();
        // Ensure the string is indeed a file URL.
        assertTrue("The resource URL should start with 'file:'", fileUrl.startsWith("file:"));
        URL result = LocationUtil.urlForResource(fileUrl);
        assertEquals(new URL(fileUrl), result);
    }

    // -------------------------------------------------------------------------
    // 5. Malformed URLs (scheme matches pattern but URL constructor fails)
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_malformedUrl_throwsMalformedURLException() {
        // This string matches the scheme regex (starts with letters + ':')
        // but is not a syntactically valid URL.
        String badUrl = "http://[invalid-ip]/";
        try {
            LocationUtil.urlForResource(badUrl);
            fail("Expected MalformedURLException for an invalid URL");
        } catch (MalformedURLException e) {
            // Expected – we only need to verify that the exception type is correct.
            assertTrue(e.getMessage().contains("Invalid"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 6. Edge cases – strings that look like a scheme but are not URLs
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_stringLooksLikeSchemeButNotUrl_throwsMalformed() {
        // "foo:" matches the SCHEME_PATTERN but is not a valid URL.
        String pseudoScheme = "foo:bar";
        try {
            LocationUtil.urlForResource(pseudoScheme);
            fail("Expected MalformedURLException for pseudo‑scheme string");
        } catch (MalformedURLException e) {
            // Expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 7. Verify that a leading colon without scheme is treated as non‑scheme
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_startsWithColon_noScheme_isTreatedAsPlainPath() throws Exception {
        // String does NOT match SCHEME_PATTERN because it does not start with an alphabetic character.
        String path = ":myResource";
        // Place a dummy resource with that exact name on the classpath.
        // In the test environment we cannot create a file, but we can verify that the method
        // attempts a loader lookup and therefore returns null → FileNotFoundException.
        try {
            LocationUtil.urlForResource(path);
            fail("Expected FileNotFoundException for a non‑existent plain path");
        } catch (FileNotFoundException e) {
            assertEquals(path, e.getMessage());
        }
    }
}
