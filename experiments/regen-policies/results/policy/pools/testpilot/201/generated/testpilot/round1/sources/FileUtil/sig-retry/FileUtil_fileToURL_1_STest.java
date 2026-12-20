package ch.qos.logback.core.util;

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
        // Verify that a real file is correctly converted to a URL.
        File tempFile = File.createTempFile("FileUtilTest", ".tmp");
        tempFile.deleteOnExit();

        URL expected = tempFile.toURI().toURL();
        URL actual = FileUtil.fileToURL(tempFile);
        assertEquals("The URL returned by fileToURL should match the file's URI URL", expected, actual);
    }

    @Test
    public void testFileToURL_NullArgument() {
        // Verify that passing a null argument results in a NullPointerException.
        try {
            FileUtil.fileToURL(null);
            fail("Expected NullPointerException when file argument is null");
        } catch (NullPointerException e) {
            // Expected exception – test passes.
        }
    }
}
