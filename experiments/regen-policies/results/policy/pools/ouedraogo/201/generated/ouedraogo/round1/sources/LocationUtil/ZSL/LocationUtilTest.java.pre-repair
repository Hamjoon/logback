package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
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
 * The tests cover:
 * <ul>
 *   <li>Null argument handling</li>
 *   <li>Plain class‑path lookup (no scheme)</li>
 *   <li>Explicit {@code classpath:} scheme (with and without leading slash)</li>
 *   <li>Empty path after {@code classpath:} → {@link MalformedURLException}</li>
 *   <li>Non‑existent resources → {@link FileNotFoundException}</li>
 *   <li>Valid absolute URL strings → {@link URL}</li>
 *   <li>Malformed URL strings → {@link MalformedURLException}</li>
 * </ul>
 *
 * The test resources are the compiled {@code LocationUtil.class} itself,
 * which is guaranteed to be on the test class‑path.
 */
public class LocationUtilTest {

    /** Helper to obtain the class‑path URL of {@link LocationUtil}. */
    private static URL getLocationUtilClassUrl() {
        // The resource path is absolute (starts with a '/')
        return LocationUtil.class.getClassLoader()
                .getResource("ch/qos/logback/core/util/LocationUtil.class");
    }

    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNullPointerException() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test
    public void urlForResource_validAbsoluteUrl_returnsUrl() throws Exception {
        String location = "http://www.example.com/test?param=value";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals(new URL(location), url);
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_malformedAbsoluteUrl_throwsMalformedURLException() throws Exception {
        // This string matches the scheme pattern but cannot be parsed as a URL
        String badUrl = "http://:";
        LocationUtil.urlForResource(badUrl);
    }

    @Test
    public void urlForResource_classpathScheme_withoutLeadingSlash_returnsUrl() throws Exception {
        // The resource exists – we use the LocationUtil class file itself.
        String path = "ch/qos/logback/core/util/LocationUtil.class";
        String location = LocationUtil.CLASSPATH_SCHEME + path;

        URL expected = getLocationUtilClassUrl();
        URL actual = LocationUtil.urlForResource(location);

        assertNotNull(actual);
        assertThat(actual, equalTo(expected));
    }

    @Test
    public void urlForResource_classpathScheme_withLeadingSlash_returnsUrl() throws Exception {
        // Same as above but with an initial '/' which should be stripped.
        String path = "/ch/qos/logback/core/util/LocationUtil.class";
        String location = LocationUtil.CLASSPATH_SCHEME + path;

        // Expected URL is the same as the resource without the leading slash.
        URL expected = getLocationUtilClassUrl();
        URL actual = LocationUtil.urlForResource(location);

        assertNotNull(actual);
        assertThat(actual, equalTo(expected));
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathScheme_emptyPath_throwsMalformedURLException() throws Exception {
        // "classpath:" with no following path
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME);
    }

    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathScheme_onlySlash_throwsMalformedURLException() throws Exception {
        // "classpath:/" – after stripping the leading slash the path length is zero.
        LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/");
    }

    @Test
    public void urlForResource_withoutScheme_existingResource_returnsUrl() throws Exception {
        // No scheme – the method should delegate to Loader.getResourceBySelfClassLoader.
        String path = "ch/qos/logback/core/util/LocationUtil.class";

        URL expected = getLocationUtilClassUrl();
        URL actual = LocationUtil.urlForResource(path);

        assertNotNull(actual);
        assertThat(actual, equalTo(expected));
    }

    @Test(expected = FileNotFoundException.class)
    public void urlForResource_withoutScheme_nonExistingResource_throwsFileNotFoundException() throws Exception {
        // Plain string that does not match any class‑path resource.
        LocationUtil.urlForResource("this/does/not/exist.xyz");
    }

    @Test(expected = FileNotFoundException.class)
    public void urlForResource_classpathScheme_nonExistingResource_throwsFileNotFoundException() throws Exception {
        // Explicit classpath scheme but the resource is absent.
        String location = LocationUtil.CLASSPATH_SCHEME + "does/not/exist.xyz";
        LocationUtil.urlForResource(location);
    }

    @Test
    public void urlForResource_pathMatchesSchemePattern_butIsNotAUrl_throwsMalformedURLException() throws Exception {
        // The string matches the regex (starts with a letter and colon) but is not a syntactically valid URL.
        // Example: "myproto:@@invalid@@"
        String bad = "myproto:@@invalid@@";
        try {
            LocationUtil.urlForResource(bad);
            fail("Expected MalformedURLException to be thrown");
        } catch (MalformedURLException e) {
            // Expected – verify the message contains the original location for easier debugging.
            assertThat(e.getMessage(), containsString(bad));
        }
    }
}
