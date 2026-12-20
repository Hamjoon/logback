package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * JUnit‑4 test suite for {@link LocationUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal usage for plain URLs, class‑path resources (with and without the {@code classpath:}
 *       prefix, with leading slash, and without any scheme)</li>
 *   <li>validation of exceptional conditions:
 *       <ul>
 *         <li>{@code null} argument → {@link NullPointerException}</li>
 *         <li>empty path after {@code classpath:} → {@link MalformedURLException}</li>
 *         <li>non‑existent class‑path resource → {@link FileNotFoundException}</li>
 *         <li>syntactically invalid URL strings → {@link MalformedURLException}</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * No mocking frameworks are used – the tests rely on real class‑loader resources that are
 * guaranteed to exist in the test runtime (the {@code LocationUtil.class} file itself).
 */
public class LocationUtilTest {

    /** Helper to obtain the URL of a known class‑path resource using the system class loader. */
    private URL getSystemResource(String path) {
        URL url = ClassLoader.getSystemClassLoader().getResource(path);
        assertNotNull("Test resource [" + path + "] must exist on the classpath", url);
        return url;
    }

    // -------------------------------------------------------------------------
    // Basic successful scenarios
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_withValidHttpUrl_returnsSameUrl() throws Exception {
        String location = "http://www.example.com/";
        URL expected = new URL(location);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals("URL returned should match the input URL", expected, actual);
    }

    @Test
    public void urlForResource_withClasspathScheme_returnsResourceUrl() throws Exception {
        String resourcePath = "ch/qos/logback/core/util/LocationUtil.class";
        String location = LocationUtil.CLASSPATH_SCHEME + resourcePath;
        URL expected = getSystemResource(resourcePath);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals("URL for classpath resource should be resolved correctly", expected, actual);
    }

    @Test
    public void urlForResource_withClasspathSchemeAndLeadingSlash_returnsResourceUrl() throws Exception {
        String resourcePath = "ch/qos/logback/core/util/LocationUtil.class";
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + resourcePath;
        URL expected = getSystemResource(resourcePath);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals("Leading '/' after classpath: must be ignored", expected, actual);
    }

    @Test
    public void urlForResource_withoutScheme_returnsClasspathResourceUrl() throws Exception {
        String resourcePath = "ch/qos/logback/core/util/LocationUtil.class";
        String location = resourcePath; // no scheme at all
        URL expected = getSystemResource(resourcePath);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals("Plain path should be treated as class‑path resource", expected, actual);
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception scenarios
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNullPointerException() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_emptyPathAfterClasspathScheme_throwsMalformed() throws Exception {
        // Both forms – with and without a trailing slash – must trigger the same error
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME);
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathSchemeWithOnlySlash_throwsMalformed() throws Exception {
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/");
    }

    @Test(expected = FileNotFoundException.class)
    public void urlForResource_nonExistentClasspathResource_throwsFileNotFound() throws Exception {
        String location = "nonexistent.file";
        LocationUtil.urlForResource(location);
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_malformedUrlString_throwsMalformed() throws Exception {
        // The string looks like a URL but violates RFC syntax (illegal character in scheme)
        String location = "ht!tp://bad-url";
        LocationUtil.urlForResource(location);
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_schemeLikeButInvalidUrl_throwsMalformed() throws Exception {
        // Matches the SCHEME_PATTERN, so LocationUtil will try to create a URL and fail
        String location = "some:resource";
        LocationUtil.urlForResource(location);
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks (using Hamcrest for expressive assertions)
    // -------------------------------------------------------------------------

    @Test
    public void urlForResource_returnsUrlWithNonNullProtocol() throws Exception {
        String location = "http://www.example.org/";
        URL url = LocationUtil.urlForResource(location);
        assertThat(url.getProtocol(), is("http"));
    }

    @Test
    public void urlForResource_classpathResource_hasProtocolFileOrJar() throws Exception {
        String resourcePath = "ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(resourcePath);
        // Depending on the execution environment the protocol may be "file" (IDE) or "jar"
        assertThat(url.getProtocol(), anyOf(is("file"), is("jar")));
    }
}
