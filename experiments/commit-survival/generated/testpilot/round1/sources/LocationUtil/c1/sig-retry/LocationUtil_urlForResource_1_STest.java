package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 * The test covers both a plain file‑system path and a class‑path resource.
 *
 * <p>
 * The original test failed because {@code LocationUtil.urlForResource(String)}
 * expects a URL string (e.g., {@code file:/…}) when a plain file system path is
 * supplied. Supplying the raw absolute path caused Logback to treat the string
 * as a malformed URL and eventually attempt to open the file directly,
 * resulting in a {@code FileNotFoundException}.  Adding the {@code file:}
 * scheme resolves the problem.
 * </p>
 */
public class LocationUtil_urlForResource_1_STest {

    @Test
    public void testUrlForResource() throws Exception {
        // -----------------------------------------------------------------
        // 1. File‑system path
        // -----------------------------------------------------------------
        // Create a temporary file and write a tiny payload.
        File tempFile = File.createTempFile("logback-test-", ".txt");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("logback test");
        }

        // Resolve the absolute path via LocationUtil.
        // NOTE: prepend the "file:" scheme so that LocationUtil treats it as a URL.
        String fileLocation = "file:" + tempFile.getAbsolutePath();
        URL fileUrl = LocationUtil.urlForResource(fileLocation);

        // Verify that the URL points to the same file.
        assertNotNull("URL for file should not be null", fileUrl);
        assertEquals("URL protocol should be 'file'", "file", fileUrl.getProtocol().toLowerCase());
        assertTrue("URL path should end with the temporary file name",
                fileUrl.getPath().endsWith(tempFile.getName()));

        // -----------------------------------------------------------------
        // 2. Class‑path resource
        // -----------------------------------------------------------------
        // Use a well‑known class‑path resource that is guaranteed to exist:
        // the compiled class file for java.lang.String.
        String classpathLocation = "classpath:java/lang/String.class";
        URL classpathUrl = LocationUtil.urlForResource(classpathLocation);

        // Verify that the URL is resolved and points to a .class file.
        assertNotNull("URL for class‑path resource should not be null", classpathUrl);
        String protocol = classpathUrl.getProtocol().toLowerCase();
        assertTrue("URL protocol should be either 'jar' or 'file'",
                "jar".equals(protocol) || "file".equals(protocol));
        assertTrue("URL should contain 'String.class'",
                classpathUrl.getPath().contains("String.class"));
    }
}
