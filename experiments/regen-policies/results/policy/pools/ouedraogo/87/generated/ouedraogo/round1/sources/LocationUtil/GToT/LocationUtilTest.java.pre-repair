/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.util.LocationUtil}.
 *
 * The tests cover:
 *   1. Normal usage for each supported location format.
 *   2. Edge‑case handling and exception throwing.
 *
 * The test class does **not** use any mocking frameworks – it relies on real
 * resources that are available on the test classpath (the {@code LocationUtil}
 * class itself) and temporary files created at runtime.
 */
package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

public class LocationUtilTest {

    /* ---------------------------------------------------------------------- */
    /*  JUnit rule to create a temporary file for the "file:" URL test case.   */
    /* ---------------------------------------------------------------------- */
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /* ---------------------------------------------------------------------- */
    /*  1.  Successful conversion – absolute URL (e.g. HTTP)                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void urlForResource_httpUrl_returnsSameUrl() throws Exception {
        String httpLocation = "http://www.example.com/";
        URL url = LocationUtil.urlForResource(httpLocation);
        assertNotNull(url);
        assertEquals(httpLocation, url.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Successful conversion – file URL (temporary file)                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void urlForResource_fileUrl_returnsSameUrl() throws Exception {
        // create a temporary file on the filesystem
        File tempFile = temporaryFolder.newFile("temp.txt");
        String fileLocation = tempFile.toURI().toURL().toString(); // e.g. "file:/tmp/.../temp.txt"
        URL url = LocationUtil.urlForResource(fileLocation);
        assertNotNull(url);
        assertEquals(fileLocation, url.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Successful conversion – classpath resource with explicit scheme   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void urlForResource_classpathScheme_returnsResourceUrl() throws Exception {
        // Use the LocationUtil class itself as a known class‑path resource
        String classpathLocation = "classpath:ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(classpathLocation);
        assertNotNull(url);
        // The URL returned by the utility must point to the same resource as the
        // class loader would resolve.
        URL expected = Loader.getResourceBySelfClassLoader(
                "ch/qos/logback/core/util/LocationUtil.class");
        assertEquals(expected, url);
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Successful conversion – classpath resource without explicit scheme*/
    /* ---------------------------------------------------------------------- */
    @Test
    public void urlForResource_withoutScheme_returnsClasspathResource() throws Exception {
        String location = "ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        URL expected = Loader.getResourceBySelfClassLoader(location);
        assertEquals(expected, url);
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  Class‑path scheme with leading slash – the slash must be stripped  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void urlForResource_classpathSchemeWithLeadingSlash_stripsSlash() throws Exception {
        String location = "classpath:/ch/qos/logback/core/util/LocationUtil.class";
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        URL expected = Loader.getResourceBySelfClassLoader(
                "ch/qos/logback/core/util/LocationUtil.class");
        assertEquals(expected, url);
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  Null argument – should raise NullPointerException                 */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void urlForResource_nullLocation_throwsNPE() throws Exception {
        LocationUtil.urlForResource(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  7.  Empty class‑path after the scheme – should raise MalformedURL     */
    /* ---------------------------------------------------------------------- */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathEmptyPath_throwsMalformedURLException() throws Exception {
        LocationUtil.urlForResource("classpath:");
    }

    /* ---------------------------------------------------------------------- */
    /*  8.  Class‑path scheme with only a slash – becomes empty after strip   */
    /* ---------------------------------------------------------------------- */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_classpathSlashOnly_throwsMalformedURLException() throws Exception {
        LocationUtil.urlForResource("classpath:/");
    }

    /* ---------------------------------------------------------------------- */
    /*  9.  Invalid URL syntax – should raise MalformedURLException            */
    /* ---------------------------------------------------------------------- */
    @Test(expected = MalformedURLException.class)
    public void urlForResource_malformedUrl_throwsMalformedURLException() throws Exception {
        // Missing ':' after the scheme name
        LocationUtil.urlForResource("http//invalid-url");
    }

    /* ---------------------------------------------------------------------- */
    /* 10.  Non‑existent class‑path resource – should raise FileNotFoundException */
    /* ---------------------------------------------------------------------- */
    @Test(expected = FileNotFoundException.class)
    public void urlForResource_nonexistentClasspathResource_throwsFileNotFoundException() throws Exception {
        LocationUtil.urlForResource("nonexistent/resource/does/not/exist.txt");
    }

    /* ---------------------------------------------------------------------- */
    /* 11.  Non‑scheme string that cannot be found – also FileNotFoundException */
    /* ---------------------------------------------------------------------- */
    @Test(expected = FileNotFoundException.class)
    public void urlForResource_nonSchemeNotFound_throwsFileNotFoundException() throws Exception {
        // This string does not match the SCHEME_PATTERN and is not a class‑path resource
        LocationUtil.urlForResource("com/unknown/Imaginary.class");
    }
}
