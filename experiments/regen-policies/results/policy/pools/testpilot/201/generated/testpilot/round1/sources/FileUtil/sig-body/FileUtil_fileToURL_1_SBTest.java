package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;

/**
 * Tests for {@link FileUtil#fileToURL(File)}.
 */
public class FileUtil_fileToURL_1_SBTest {

    @Test
    public void testFileToURL() throws Exception {
        // ----- normal case: existing temporary file -----
        File tempFile = File.createTempFile("FileUtilTest", ".tmp");
        tempFile.deleteOnExit();

        URL url = FileUtil.fileToURL(tempFile);
        assertNotNull("URL should not be null", url);
        // The URL produced by the method must be identical to the one obtained via the standard API.
        assertEquals("URL should match file's URI", tempFile.toURI().toURL(), url);

        // ----- edge case: null argument -----
        try {
            FileUtil.fileToURL(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected behaviour – the method does not guard against null.
        }
    }
}
