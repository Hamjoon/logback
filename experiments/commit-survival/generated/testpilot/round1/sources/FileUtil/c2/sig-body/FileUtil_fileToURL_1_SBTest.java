package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.net.URI;

public class FileUtil_fileToURL_1_SBTest {

    @Test
    public void testFileToURL() throws Exception {
        // ----- normal temporary file -----
        File tempFile = File.createTempFile("testFileToURL", ".txt");
        tempFile.deleteOnExit();

        URL url = FileUtil.fileToURL(tempFile);
        assertNotNull("URL should not be null", url);
        assertEquals("URL protocol must be 'file'", "file", url.getProtocol());

        // Convert back to a File via URI to verify proper encoding/decoding
        File fileFromUrl = new File(url.toURI());
        assertEquals("File obtained from URL should equal the original file",
                tempFile.getAbsoluteFile(), fileFromUrl.getAbsoluteFile());

        // ----- file with spaces in its name -----
        File parentDir = tempFile.getParentFile();
        File spacedFile = new File(parentDir, "spaced name.txt");
        // Ensure the file exists
        assertTrue("Failed to create file with spaces", spacedFile.createNewFile());
        spacedFile.deleteOnExit();

        URL spacedUrl = FileUtil.fileToURL(spacedFile);
        assertNotNull("URL for spaced file should not be null", spacedUrl);
        assertEquals("URL protocol must be 'file' for spaced file", "file", spacedUrl.getProtocol());

        File spacedFileFromUrl = new File(spacedUrl.toURI());
        assertEquals("File obtained from spaced URL should equal the original spaced file",
                spacedFile.getAbsoluteFile(), spacedFileFromUrl.getAbsoluteFile());
    }
}
