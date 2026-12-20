package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URISyntaxException;

/**
 * Tests for {@link FileUtil#fileToURL(File)}.
 */
public class FileUtil_fileToURL_1_STest {

    @Test
    public void testFileToURL() throws IOException, URISyntaxException {
        // ----- Positive case: a real temporary file should be converted to a proper file URL -----
        File tempFile = File.createTempFile("logback-test-", ".tmp");
        try {
            // Ensure the file exists
            assertTrue("Temp file should exist", tempFile.exists());

            URL url = FileUtil.fileToURL(tempFile);
            assertNotNull("URL should not be null", url);
            assertEquals("URL protocol must be 'file'", "file", url.getProtocol());

            // The URL path should end with the file name (platform‑independent check)
            String urlPath = url.getPath();
            assertTrue("URL path should contain the temporary file name",
                    urlPath.endsWith("/" + tempFile.getName()));

            // The URL should point to the same canonical file
            assertEquals("URL should resolve to the same canonical file",
                    tempFile.getCanonicalFile(),
                    new File(url.toURI()).getCanonicalFile());
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- Negative case: passing null should result in a NullPointerException -----
        try {
            FileUtil.fileToURL(null);
            fail("Calling fileToURL(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
