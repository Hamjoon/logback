package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Comprehensive JUnit4 test suite for {@link LocationUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null argument handling</li>
 *   <li>Resources without an explicit URL scheme (treated as class‑path resources)</li>
 *   <li>The {@code classpath:} pseudo‑scheme – with and without a leading slash, and with an empty path</li>
 *   <li>Valid absolute URLs (http, file, etc.)</li>
 *   <li>Malformed URLs that match the scheme pattern but are syntactically invalid</li>
 *   <li>Non‑existent class‑path resources resulting in {@link FileNotFoundException}</li>
 * </ul>
 *
 * The test class uses real resources that are guaranteed to be present on the
 * test class‑path (the {@code LocationUtil.class} file itself). No mocking or
 * subclassing of library classes is performed, respecting the constraints of the
 * exercise.
 */
public class LocationUtilTest {

    /**
     * Helper that returns the class‑path location of {@code LocationUtil.class}
     * using the same format that {@link Loader#getResourceBySelfClassLoader(String)}
     * expects.
     */
    private static String getExistingClassPathResource() {
        // The resource name must be in '/'‑separated form, without a leading slash.
        return "ch/qos/logback/core/util/LocationUtil.class";
    }

    @Test(expected = NullPointerException.class)
    public void testUrlForResource_NullLocation_ThrowsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    @Test
    public void testUrlForResource_NoScheme_UsesClassLoader() throws Exception {
        String resource = getExistingClassPathResource();
        URL url = LocationUtil.urlForResource(resource);
        assertNotNull("URL should not be null for an existing class‑path resource", url);
        // The URL should point to a .class file and end with the resource name.
        assertThat(url.toString(), Matchers.endsWith(resource));
    }

    @Test
    public void testUrlForResource_ClasspathScheme_WithLeadingSlash() throws Exception {
        String resource = getExistingClassPathResource();
        String location = LocationUtil.CLASSPATH_SCHEME + "/" + resource;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should not be null for classpath: location with leading slash", url);
        assertThat(url.toString(), Matchers.endsWith(resource));
    }

    @Test
    public void testUrlForResource_ClasspathScheme_WithoutLeadingSlash() throws Exception {
        String resource = getExistingClassPathResource();
        String location = LocationUtil.CLASSPATH_SCHEME + resource;
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should not be null for classpath: location without leading slash", url);
        assertThat(url.toString(), Matchers.endsWith(resource));
    }

    @Test
    public void testUrlForResource_ClasspathScheme_EmptyPath_ThrowsMalformedURLException() {
        String[] badLocations = {
                LocationUtil.CLASSPATH_SCHEME,
                LocationUtil.CLASSPATH_SCHEME + "/"
        };
        for (String loc : badLocations) {
            try {
                LocationUtil.urlForResource(loc);
                fail("Expected MalformedURLException for location: \"" + loc + "\"");
            } catch (MalformedURLException e) {
                // Expected – verify the message mentions "path is required"
                assertThat(e.getMessage(), Matchers.containsString("path is required"));
            } catch (Exception e) {
                fail("Unexpected exception type " + e.getClass() + " for location: \"" + loc + "\"");
            }
        }
    }

    @Test
    public void testUrlForResource_ValidAbsoluteUrl() throws Exception {
        String location = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should be returned for a valid absolute URL", url);
        assertEquals("Returned URL should match the input string", location, url.toString());
    }

    @Test
    public void testUrlForResource_MalformedAbsoluteUrl_ThrowsMalformedURLException() {
        // This string matches the SCHEME_PATTERN (starts with "http:") but is not a syntactically valid URL.
        String malformed = "http://";
        try {
            LocationUtil.urlForResource(malformed);
            fail("Expected MalformedURLException for malformed URL");
        } catch (MalformedURLException e) {
            // Expected outcome
        } catch (Exception e) {
            fail("Unexpected exception type: " + e.getClass());
        }
    }

    @Test
    public void testUrlForResource_NonExistentClasspathResource_ThrowsFileNotFoundException() {
        String nonExistent = "nonexistent/resource/does/not/exist.xyz";
        try {
            LocationUtil.urlForResource(nonExistent);
            fail("Expected FileNotFoundException for a non‑existent class‑path resource");
        } catch (FileNotFoundException e) {
            // Expected – verify that the message contains the original location string
            assertThat(e.getMessage(), Matchers.containsString(nonExistent));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e.getClass());
        }
    }

    @Test
    public void testUrlForResource_FileScheme() throws Exception {
        // Use the "file:" scheme pointing to the current class file.
        String path = getExistingClassPathResource();
        URL classUrl = Loader.getResourceBySelfClassLoader(path);
        assertNotNull("Pre‑condition: class file must be found", classUrl);
        String location = "file:" + classUrl.getPath();

        URL url = LocationUtil.urlForResource(location);
        assertNotNull("URL should be resolved for file: scheme", url);
        // The URL produced by LocationUtil should be equal to the one we built manually.
        assertEquals("File URL should match the expected location", new URL(location), url);
    }
}
