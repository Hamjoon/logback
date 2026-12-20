package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocationUtil}.
 *
 * <p>All test cases are written without any external mocking framework – they
 * rely only on the public API of {@link LocationUtil} and the {@code Loader}
 * class that lives in the same package.  The tests use resources that are
 * guaranteed to be present on the test class‑path (the compiled {@code
 * LocationUtil.class} file itself) to verify class‑path based look‑ups.</p>
 */
public class LocationUtilTest {

    /** Fully‑qualified path of this class as a class‑path resource. */
    private static final String THIS_CLASS_RESOURCE =
            "ch/qos/logback/core/util/LocationUtil.class";

    /** A URL that is syntactically correct and does not require any class‑path lookup. */
    private static final String VALID_ABSOLUTE_URL = "http://www.example.com/";

    /** Helper that asserts that a URL points to the same resource as {@code expected}. */
    private static void assertSameResource(URL actual, URL expected) {
        // Two URLs are considered the same if their external forms match.
        assertEquals(expected.toExternalForm(), actual.toExternalForm());
    }

    /*---------------------------------------------------------------------*/
    /* 1. Null location – should throw NullPointerException                 */
    /*---------------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    /*---------------------------------------------------------------------*/
    /* 2. No scheme (plain class‑path location) – should be resolved via   */
    /*    Loader.getResourceBySelfClassLoader                               */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_plainClasspathLocation_resolves() throws Exception {
        URL expected = Loader.getResourceBySelfClassLoader(THIS_CLASS_RESOURCE);
        assertNotNull("Test pre‑condition – resource must exist on class‑path", expected);

        URL actual = LocationUtil.urlForResource(THIS_CLASS_RESOURCE);
        assertNotNull(actual);
        assertSameResource(actual, expected);
    }

    /*---------------------------------------------------------------------*/
    /* 3. classpath: scheme without leading slash                           */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_classpathScheme_noLeadingSlash_resolves() throws Exception {
        String location = LocationUtil.CLASSPATH_SCHEME + THIS_CLASS_RESOURCE;
        URL expected = Loader.getResourceBySelfClassLoader(THIS_CLASS_RESOURCE);
        assertNotNull(expected);

        URL actual = LocationUtil.urlForResource(location);
        assertNotNull(actual);
        assertSameResource(actual, expected);
    }

    /*---------------------------------------------------------------------*/
    /* 4. classpath: scheme with leading slash – the slash must be stripped*/
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_classpathScheme_withLeadingSlash_resolves() throws Exception {
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + THIS_CLASS_RESOURCE;
        URL expected = Loader.getResourceBySelfClassLoader(THIS_CLASS_RESOURCE);
        assertNotNull(expected);

        URL actual = LocationUtil.urlForResource(location);
        assertNotNull(actual);
        assertSameResource(actual, expected);
    }

    /*---------------------------------------------------------------------*/
    /* 5. classpath: scheme with empty path – should throw MalformedURL   */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_classpathScheme_emptyPath_throwsMalformedURLException() {
        String location = LocationUtil.CLASSPATH_SCHEME; // "classpath:"
        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException because path is missing");
        } catch (MalformedURLException e) {
            assertThat(e.getMessage(), containsString("path is required"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /*---------------------------------------------------------------------*/
    /* 6. classpath: scheme with only a slash – also malformed               */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_classpathScheme_onlySlash_throwsMalformedURLException() {
        String location = LocationUtil.CLASSPATH_SCHEME + "/";
        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException because path is missing after stripping '/'");
        } catch (MalformedURLException e) {
            assertThat(e.getMessage(), containsString("path is required"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /*---------------------------------------------------------------------*/
    /* 7. Valid absolute URL – should be returned unchanged                */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_validAbsoluteUrl_returnsUrl() throws Exception {
        URL expected = new URL(VALID_ABSOLUTE_URL);
        URL actual = LocationUtil.urlForResource(VALID_ABSOLUTE_URL);
        assertNotNull(actual);
        assertSameResource(actual, expected);
    }

    /*---------------------------------------------------------------------*/
    /* 8. Invalid absolute URL – should result in MalformedURLException   */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_invalidAbsoluteUrl_throwsMalformedURLException() {
        String badUrl = "ht!tp://invalid^url";
        try {
            LocationUtil.urlForResource(badUrl);
            fail("Expected MalformedURLException for syntactically invalid URL");
        } catch (MalformedURLException e) {
            // Expected – nothing else to assert
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /*---------------------------------------------------------------------*/
    /* 9. Non‑existent plain class‑path resource – should throw           */
    /*    FileNotFoundException                                            */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_nonExistingPlainClasspath_throwsFileNotFoundException() {
        String missing = "nonexistent/resource/does/not/exist.txt";
        try {
            LocationUtil.urlForResource(missing);
            fail("Expected FileNotFoundException for missing class‑path resource");
        } catch (FileNotFoundException e) {
            assertThat(e.getMessage(), is(missing));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /*---------------------------------------------------------------------*/
    /* 10. Non‑existent classpath: scheme resource – should throw          */
    /*     FileNotFoundException                                            */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_nonExistingClasspathScheme_throwsFileNotFoundException() {
        String location = LocationUtil.CLASSPATH_SCHEME + "missing/resource.txt";
        try {
            LocationUtil.urlForResource(location);
            fail("Expected FileNotFoundException for missing class‑path resource");
        } catch (FileNotFoundException e) {
            assertThat(e.getMessage(), is(location));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /*---------------------------------------------------------------------*/
    /* 11. URL with a different scheme (e.g., file:) – should be handled   */
    /*     by the generic URL path (new URL(...))                           */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_fileScheme_returnsUrl() throws Exception {
        // Use a temporary file to obtain a valid "file:" URL.
        java.io.File temp = java.io.File.createTempFile("locationutil-test", ".tmp");
        temp.deleteOnExit();
        String fileUrl = temp.toURI().toURL().toExternalForm();

        URL actual = LocationUtil.urlForResource(fileUrl);
        assertNotNull(actual);
        assertSameResource(actual, new URL(fileUrl));
    }

    /*---------------------------------------------------------------------*/
    /* 12. Scheme pattern detection – ensure strings that look like a URL  */
    /*     but are not classpath are passed to new URL().                 */
    /*---------------------------------------------------------------------*/
    @Test
    public void urlForResource_stringMatchesSchemePatternButNotClasspath_isTreatedAsUrl() throws Exception {
        // The string "mailto:someone@example.com" matches the scheme regex but is not a class‑path.
        String mailto = "mailto:someone@example.com";
        URL actual = LocationUtil.urlForResource(mailto);
        assertNotNull(actual);
        // The URL class knows how to parse a mailto URL.
        assertEquals(mailto, actual.toExternalForm());
    }
}
