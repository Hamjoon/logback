package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileUtil_fileToURL_1_SBTest {

    @Test
    public void testFileToURL() throws Exception {
        // 1. Verify conversion of a regular file
        Path tempFilePath = Files.createTempFile("testFileToURL", ".txt");
        File tempFile = tempFilePath.toFile();
        tempFile.deleteOnExit();

        URL fileUrl = FileUtil.fileToURL(tempFile);
        assertNotNull("URL should not be null for an existing file", fileUrl);
        assertEquals("URL protocol should be 'file'", "file", fileUrl.getProtocol());
        // The URL should point to the same absolute path as the original file
        assertEquals("URL should resolve to the original file path",
                tempFile.getAbsolutePath(),
                new File(fileUrl.toURI()).getAbsolutePath());

        // 2. Verify conversion of a directory (FileUtil should handle any File)
        Path tempDirPath = Files.createTempDirectory("testDir");
        File tempDir = tempDirPath.toFile();
        tempDir.deleteOnExit();

        URL dirUrl = FileUtil.fileToURL(tempDir);
        assertNotNull("URL should not be null for a directory", dirUrl);
        assertEquals("URL protocol should be 'file' for a directory", "file", dirUrl.getProtocol());
        assertEquals("Directory URL should resolve to the original directory path",
                tempDir.getAbsolutePath(),
                new File(dirUrl.toURI()).getAbsolutePath());
    }
}
