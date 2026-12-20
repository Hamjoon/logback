package ch.qos.logback.core.util;

import org.junit.Test;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LocationUtilTest {

    /**
     * Helper that returns the class‑file path of this test class.
     * Example: "ch/qos/logback/core/util/LocationUtilTest.class"
     */
    private static String getOwnClassResourcePath() {
        return LocationUtilTest.class.getName().replace('.', '/') + ".class";
    }

    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNullPointerException() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test
    public void urlForResource_existingClasspathResource_withoutScheme_returnsUrl()
            throws Exception {
        String resourcePath = getOwnClassResourcePath();
        URL url = LocationUtil.urlForResource(resourcePath);
        assertNotNull("URL should not be null for an existing classpath resource", url);
        assertThat(url.toString(), endsWith(resourcePath));
    }

    @Test
    public void urlForResource_existingClasspathResource_withClasspathSchemeNoLeadingSlash_returnsUrl()
            throws Exception {
        String resourcePath = getOwnClassResourcePath();
        String location = LocationUtil.CLASSPATH_SCHEME + resourcePath; // no leading slash
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertThat(url.toString(), endsWith(resourcePath));
    }

    @Test
    public void urlForResource_existingClasspathResource_withClasspathSchemeLeadingSlash_returnsUrl()
            throws Exception {
        String resourcePath = getOwnClassResourcePath();
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + resourcePath; // leading slash
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertThat(url.toString(), endsWith(resourcePath));
    }

    @Test
    public void urlForResource_classpathSchemeEmptyPath_throwsMalformedURLException() {
        String location = LocationUtil.CLASSPATH_SCHEME; // no path at all
        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException for empty classpath path");
        } catch (MalformedURLException e) {
            assertThat(e.getMessage(), containsString("path is required"));
        } catch (Exception e) {
            fail("Expected MalformedURLException but got: " + e);
        }
    }

    @Test
    public void urlForResource_validHttpUrl_returnsUrl() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals("http", url.getProtocol());
        assertEquals("www.example.com", url.getHost());
    }

    @Test
    public void urlForResource_unknownSchemeValidUrl_returnsUrl() throws Exception {
        String location = "foo:bar";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals("foo", url.getProtocol());
        assertEquals("bar", url.getPath());
    }

    @Test
    public void urlForResource_nonexistentClasspathResource_throwsFileNotFoundException() {
        String bogusResource = "this/does/not/exist-12345.xyz";
        try {
            LocationUtil.urlForResource(bogusResource);
            fail("Expected FileNotFoundException for a missing classpath resource");
        } catch (FileNotFoundException e) {
            assertThat(e.getMessage(), is(bogusResource));
        } catch (Exception e) {
            fail("Expected FileNotFoundException but got: " + e);
        }
    }

    @Test
    public void urlForResource_malformedUrl_throwsMalformedURLException() {
        // URL constructor will reject this because of the illegal space character
        String location = "http://example .com";
        try {
            LocationUtil.urlForResource(location);
            fail("Expected MalformedURLException for an illegal URL");
        } catch (MalformedURLException e) {
            // expected
        } catch (Exception e) {
            fail("Expected MalformedURLException but got: " + e);
        }
    }
}
