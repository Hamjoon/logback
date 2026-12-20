package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Test suite for {@link LocationUtil}.
 *
 * Public methods extracted:
 * <ul>
 *   <li>public static URL urlForResource(String location) throws MalformedURLException, FileNotFoundException</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge‑cases and the documented exception
 * contract.
 */
public class LocationUtilTest {

    /**
     * Verify that a well‑formed absolute URL is returned unchanged.
     */
    @Test
    public void testUrlForResource_WithHttpUrl_ReturnsSameUrl() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals(location, url.toString());
    }

    /**
     * Verify that a class‑path resource using the {@code classpath:} scheme is
     * located correctly.
     */
    @Test
    public void testUrlForResource_WithClasspathScheme_ReturnsUrl() throws Exception {
        // The test class itself is guaranteed to be on the class‑path.
        String location = "classpath:ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        // The URL should point to the .class file of this class.
        assertTrue(url.toString().endsWith("LocationUtil.class"));
    }

    /**
     * Verify that a plain (no scheme) class‑path resource is located via the
     * self‑class‑loader.
     */
    @Test
    public void testUrlForResource_WithNoScheme_ResourceExists_ReturnsUrl() throws Exception {
        String location = "ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertTrue(url.toString().endsWith("LocationUtil.class"));
    }

    /**
     * {@code null} as location must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testUrlForResource_NullLocation_ThrowsNullPointerException() throws Exception {
        LocationUtil.urlForResource(null);
    }

    /**
     * An empty path after the {@code classpath:} prefix is illegal and must
     * trigger a {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void testUrlForResource_EmptyClasspathPath_ThrowsMalformedURLException() throws Exception {
        LocationUtil.urlForResource("classpath:");
    }

    /**
     * A {@code classpath:} location that points to a non‑existent resource must
     * result in a {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void testUrlForResource_NonexistentClasspath_ThrowsFileNotFoundException() throws Exception {
        LocationUtil.urlForResource("classpath:nonexistent/resource/does/not/exist.txt");
    }

    /**
     * A location without a scheme that cannot be resolved on the class‑loader
     * must also raise {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void testUrlForResource_NonexistentNoScheme_ThrowsFileNotFoundException() throws Exception {
        LocationUtil.urlForResource("nonexistent/resource/does/not/exist.txt");
    }

    /**
     * A syntactically invalid URL (matches the scheme pattern but cannot be
     * parsed) must cause {@link MalformedURLException}.
     */
    @Test(expected = MalformedURLException.class)
    public void testUrlForResource_MalformedUrl_ThrowsMalformedURLException() throws Exception {
        // "http:// " is syntactically wrong (contains a space).
        LocationUtil.urlForResource("http:// ");
    }
}
