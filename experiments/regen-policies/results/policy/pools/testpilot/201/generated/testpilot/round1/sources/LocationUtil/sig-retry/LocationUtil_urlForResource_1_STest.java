package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.FileNotFoundException;
import java.net.URL;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 *
 * The original test failed because {@code LocationUtil.urlForResource(String)} expects a
 * *resource identifier* that can be interpreted either as a class‑path resource name or as a
 * {@code file:} URL. Supplying a plain absolute file system path (e.g. {@code /tmp/foo.txt})
 * caused the method to treat the string as a class‑path resource, skip the file‑system
 * fallback and ultimately throw {@link FileNotFoundException}.  The fix is to pass a proper
 * {@code file:} URL (obtained via {@code File#toURI()}) when testing the file‑system branch.
 */
public class LocationUtil_urlForResource_1_STest {

    @Test
    public void testUrlForResource() throws Exception {
        // -----------------------------------------------------------------
        // 1. Resolve a known class‑path resource.
        // -----------------------------------------------------------------
        String classpathLocation = "ch/qos/logback/core/util/LocationUtil.class";
        URL expectedClasspathUrl = Thread.currentThread()
                                          .getContextClassLoader()
                                          .getResource(classpathLocation);
        assertNotNull("Classpath resource must be present for the test", expectedClasspathUrl);

        URL actualClasspathUrl = LocationUtil.urlForResource(classpathLocation);
        assertEquals("Classpath resource URL should match the class‑loader URL",
                     expectedClasspathUrl, actualClasspathUrl);

        // -----------------------------------------------------------------
        // 2. Resolve a temporary file on the file system.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("locutil_test_", ".txt");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("logback test");
        }

        // Pass a proper file URL (e.g. "file:/tmp/locutil_test_12345.txt")
        String fileUrlString = tempFile.toURI().toString();
        URL actualFileUrl = LocationUtil.urlForResource(fileUrlString);
        assertNotNull("File URL must not be null", actualFileUrl);
        assertEquals("File URL must use the file protocol", "file", actualFileUrl.getProtocol());

        URL expectedFileUrl = tempFile.getAbsoluteFile().toURI().toURL();
        assertEquals("File URL should point to the temporary file", expectedFileUrl, actualFileUrl);

        // -----------------------------------------------------------------
        // 3. Verify that a non‑existent resource triggers FileNotFoundException.
        // -----------------------------------------------------------------
        String missingResource = "nonexistent_resource_12345.xyz";
        try {
            LocationUtil.urlForResource(missingResource);
            fail("Expected FileNotFoundException for a missing resource");
        } catch (FileNotFoundException e) {
            // Expected – test passes.
        }
    }
}
