package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.net.URL;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 */
public class LocationUtil_urlForResource_1_STest {

    @Test
    public void testUrlForResource() throws Exception {
        // ----- Test a plain file system path -----
        File tempFile = File.createTempFile("logback-test", ".txt");
        tempFile.deleteOnExit();
        String absolutePath = tempFile.getAbsolutePath();

        // Prefix the absolute path with "file:" so that LocationUtil treats it as a file URL
        String fileLocation = "file:" + absolutePath;
        URL fileUrl = LocationUtil.urlForResource(fileLocation);
        assertNotNull("URL for file path should not be null", fileUrl);
        assertEquals("URL protocol should be 'file' for a file system path", "file", fileUrl.getProtocol());

        // Convert back to a File to compare canonical paths
        assertEquals("URL should point to the original file",
                tempFile.getCanonicalFile(),
                new File(fileUrl.toURI()).getCanonicalFile());

        // ----- Test a classpath resource -----
        // Use this test class itself as a known classpath resource
        String resourcePath = LocationUtil_urlForResource_1_STest.class.getName()
                .replace('.', '/') + ".class";
        String classpathLocation = "classpath:" + resourcePath;

        URL classpathUrl = LocationUtil.urlForResource(classpathLocation);
        assertNotNull("URL for classpath resource should not be null", classpathUrl);
        // The URL should contain the resource path we asked for
        assertThat("Classpath URL should contain the resource name",
                classpathUrl.toString(),
                Matchers.containsString(resourcePath));
    }
}
