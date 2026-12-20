package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

public class LocationUtilTest {

    /**
     * Verify that a {@code null} argument results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void urlForResource_NullLocation_ThrowsNullPointerException() throws Exception {
        LocationUtil.urlForResource(null);
    }

    /**
     * A well‑formed HTTP URL should be returned unchanged.
     */
    @Test
    public void urlForResource_ValidHttpUrl_ReturnsSameUrl() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals(location, url.toString());
    }

    /**
     * A syntactically invalid URL should cause {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_MalformedUrl_ThrowsMalformedURLException() throws Exception {
        // “http://” is not a complete URL (no host)
        LocationUtil.urlForResource("http://");
    }

    /**
     * When the location does not contain a scheme it is interpreted as a
     * class‑path resource.  The test uses a known class file that is always
     * present on the class‑path.
     */
    @Test
    public void urlForResource_ClasspathResourceWithoutScheme_ReturnsUrl() throws Exception {
        // Resource path for this class (no leading slash)
        String resourcePath = "ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(resourcePath);
        assertNotNull(url);
        // The returned URL should point to a .class file and end with the requested path
        assertTrue(url.toString().endsWith(resourcePath));
    }

    /**
     * A non‑existent class‑path resource (no scheme) must result in
     * {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void urlForResource_NonexistentClasspathResource_ThrowsFileNotFoundException() throws Exception {
        LocationUtil.urlForResource("nonexistent/resource/does/not/exist.txt");
    }

    /**
     * A location starting with {@code classpath:} is treated as a class‑path
     * resource.  The leading {@code classpath:} and an optional leading slash
     * must be stripped before the lookup.
     */
    @Test
    public void urlForResource_ValidClasspathScheme_ReturnsUrl() throws Exception {
        // The same resource as above, but accessed via the explicit scheme.
        String location = "classpath:ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertTrue(url.toString().endsWith("ch/qos/logback/core/util/LocationUtil.class"));
    }

    /**
     * A {@code classpath:} location that does not contain a path after the
     * scheme should raise {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_EmptyClasspathScheme_ThrowsMalformedURLException() throws Exception {
        LocationUtil.urlForResource("classpath:");
    }

    /**
     * When a {@code classpath:} location begins with a leading slash, the
     * implementation must strip it before performing the lookup.
     */
    @Test
    public void urlForResource_ClasspathSchemeWithLeadingSlash_StripsSlash() throws Exception {
        String location = "classpath:/ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertTrue(url.toString().endsWith("ch/qos/logback/core/util/LocationUtil.class"));
    }

    /**
     * A location that matches the scheme pattern but is not a recognized
     * protocol (e.g., {@code foo:bar}) should be passed to {@link URL}
     * constructor, which will throw {@link MalformedURLException} for an
     * unknown protocol.
     */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_UnknownScheme_ThrowsMalformedURLException() throws Exception {
        LocationUtil.urlForResource("foo:some/thing");
    }
}
