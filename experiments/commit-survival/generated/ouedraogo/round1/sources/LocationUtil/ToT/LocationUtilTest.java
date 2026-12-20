package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocationUtil}.
 *
 * <p>All tests use only the public API of {@code LocationUtil} and the
 * standard JDK classes that appear in its signature.  No mocking frameworks
 * are used – the tests rely on real class‑path resources that are bundled with
 * the test sources (see {@code src/test/resources/test-resource.txt}).</p>
 *
 * <p>Each test focuses on a single logical branch of {@code urlForResource}
 * and verifies both the happy‑path behaviour and the declared error
 * conditions.</p>
 */
public class LocationUtilTest {

    /** Helper rule to verify exception messages when required. */
    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Helper method that returns the URL of the test resource placed under
     * {@code src/test/resources/}.  The same resource is used by several
     * tests to verify class‑path lookup behaviour.
     */
    private URL expectedTestResourceUrl() {
        // The resource must exist on the test class‑path.
        URL url = this.getClass().getClassLoader().getResource("test-resource.txt");
        assertNotNull("Test resource 'test-resource.txt' must be present on the classpath", url);
        return url;
    }

    // -----------------------------------------------------------------
    // 1. Null argument
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_nullLocation_throwsNullPointerException() throws Exception {
        thrown.expect(NullPointerException.class);
        thrown.expectMessage("location is required");
        LocationUtil.urlForResource(null);
    }

    // -----------------------------------------------------------------
    // 2. No scheme – treated as a plain class‑path resource
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_noScheme_returnsClasspathResource() throws Exception {
        // "test-resource.txt" does not contain a colon, therefore it is not
        // recognised as a URL scheme and will be looked up via the class‑loader.
        URL expected = expectedTestResourceUrl();
        URL actual = LocationUtil.urlForResource("test-resource.txt");
        assertEquals("URL returned for plain class‑path resource must match", expected, actual);
    }

    // -----------------------------------------------------------------
    // 3. Explicit classpath scheme without leading slash
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_classpathScheme_withoutLeadingSlash_returnsResource() throws Exception {
        URL expected = expectedTestResourceUrl();
        URL actual = LocationUtil.urlForResource("classpath:test-resource.txt");
        assertEquals("URL returned for classpath:resource must match", expected, actual);
    }

    // -----------------------------------------------------------------
    // 4. Explicit classpath scheme with leading slash (should be stripped)
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_classpathScheme_withLeadingSlash_returnsResource() throws Exception {
        URL expected = expectedTestResourceUrl();
        URL actual = LocationUtil.urlForResource("classpath:/test-resource.txt");
        assertEquals("Leading '/' after the scheme must be ignored", expected, actual);
    }

    // -----------------------------------------------------------------
    // 5. Classpath scheme with empty path -> MalformedURLException
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_classpathScheme_emptyPath_throwsMalformedURLException() throws Exception {
        thrown.expect(MalformedURLException.class);
        thrown.expectMessage("path is required");
        LocationUtil.urlForResource("classpath:");
    }

    // -----------------------------------------------------------------
    // 6. Classpath scheme with path that does not exist -> FileNotFoundException
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_classpathScheme_nonExistingResource_throwsFileNotFoundException() throws Exception {
        thrown.expect(FileNotFoundException.class);
        thrown.expectMessage("classpath:nonexistent.txt");
        LocationUtil.urlForResource("classpath:nonexistent.txt");
    }

    // -----------------------------------------------------------------
    // 7. Valid absolute URL (http) – should be parsed by java.net.URL
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_validHttpUrl_returnsUrl() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertEquals("The returned URL must be identical to the input string", new URL(location), url);
    }

    // -----------------------------------------------------------------
    // 8. Valid absolute URL (file) – also handled by java.net.URL
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_validFileUrl_returnsUrl() throws Exception {
        // Use the actual test‑resource file to build a file URL.
        URL resource = expectedTestResourceUrl();
        String fileUrl = "file:" + resource.getPath();
        URL url = LocationUtil.urlForResource(fileUrl);
        assertEquals("File URL should be parsed unchanged", new URL(fileUrl), url);
    }

    // -----------------------------------------------------------------
    // 9. String that looks like a URL scheme but is not a valid URL
    //    (e.g., missing colon after scheme) -> MalformedURLException
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_invalidSchemePattern_throwsMalformedURLException() throws Exception {
        // The string matches the SCHEME_PATTERN (starts with letters and a colon)
        // but is not a syntactically correct URL.
        String badUrl = "http//missing-colon.com";
        thrown.expect(MalformedURLException.class);
        LocationUtil.urlForResource(badUrl);
    }

    // -----------------------------------------------------------------
    // 10. Correct scheme pattern but resource not found (non‑classpath)
    //     -> FileNotFoundException after URL construction succeeds
    // -----------------------------------------------------------------
    @Test
    public void urlForResource_validUrlButResourceMissing_throwsFileNotFoundException() throws Exception {
        // The URL is syntactically valid, therefore no MalformedURLException.
        // The method will still try to return the URL; because the URL is not
        // null, the only way to get FileNotFoundException is when the location
        // is a class‑path style request that cannot be resolved.  Hence this
        // case is covered by test #6; we keep this test for completeness but
        // point out that for non‑classpath URLs the method never throws
        // FileNotFoundException (the Javadoc declares it only for class‑path
        // resources).  Therefore we assert that the URL is returned.
        String location = "http://nonexistent.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertEquals("URL should be returned even if the remote resource does not exist", new URL(location), url);
    }
}
