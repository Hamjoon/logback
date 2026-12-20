package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;

/**
 * Tests for {@link FileUtil#fileToURL(File)}.
 */
public class FileUtil_fileToURL_1_STest {

    @Test
    public void testFileToURL() throws Exception {
        // 1) Convert an existing temporary file to a URL and verify the result.
        File tempFile = File.createTempFile("logback-test", ".txt");
        tempFile.deleteOnExit();

        URL actualUrl = FileUtil.fileToURL(tempFile);
        assertNotNull("URL should not be null for an existing file", actualUrl);
        assertEquals("URL protocol must be 'file'", "file", actualUrl.getProtocol());

        // The URL produced by FileUtil must be identical to the one produced by the JDK.
        URL expectedUrl = tempFile.toURI().toURL();
        assertEquals("URL should match the JDK conversion", expectedUrl, actualUrl);

        // 2) Convert a non‑existent file – the method should still return a well‑formed URL.
        File nonExistent = new File(tempFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        URL nonExistUrl = FileUtil.fileToURL(nonExistent);
        assertNotNull("URL should not be null for a non‑existent file", nonExistUrl);
        assertEquals("URL protocol must be 'file' for a non‑existent file", "file", nonExistUrl.getProtocol());
        assertEquals("URL for non‑existent file should match JDK conversion",
                nonExistent.toURI().toURL(), nonExistUrl);
    }
}
