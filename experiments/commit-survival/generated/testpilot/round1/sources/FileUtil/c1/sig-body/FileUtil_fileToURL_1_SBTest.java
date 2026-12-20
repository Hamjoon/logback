package ch.qos.logback.core.util;

import java.io.File;
import java.net.URL;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileUtil_fileToURL_1_SBTest {

    @Test
    public void testFileToURL() throws Exception {
        // create a temporary file and verify that FileUtil.fileToURL returns the same URL
        File tempFile = File.createTempFile("logback-test", ".tmp");
        tempFile.deleteOnExit();

        URL expectedFileUrl = tempFile.toURI().toURL();
        URL actualFileUrl = FileUtil.fileToURL(tempFile);
        assertEquals("URL for temporary file should match", expectedFileUrl, actualFileUrl);

        // also verify that a directory is handled correctly
        File tempDir = tempFile.getParentFile();
        URL expectedDirUrl = tempDir.toURI().toURL();
        URL actualDirUrl = FileUtil.fileToURL(tempDir);
        assertEquals("URL for directory should match", expectedDirUrl, actualDirUrl);
    }
}
