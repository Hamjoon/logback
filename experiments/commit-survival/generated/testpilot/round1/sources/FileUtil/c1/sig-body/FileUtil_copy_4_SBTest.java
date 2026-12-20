package ch.qos.logback.core.util;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link FileUtil#copy(String, String)}.
 */
public class FileUtil_copy_4_SBTest {

    @Test
    public void testCopy() throws IOException, RolloverFailure {
        // ----- arrange -------------------------------------------------------
        // create a temporary source file with known content
        File srcFile = File.createTempFile("src", ".txt");
        srcFile.deleteOnExit();
        String content = "Logback test content – 1234567890\nSecond line.";
        try (FileWriter fw = new FileWriter(srcFile)) {
            fw.write(content);
        }

        // create a temporary destination file path (file does not exist yet)
        File destFile = File.createTempFile("dest", ".txt");
        destFile.delete();               // we want the copy to create it
        destFile.deleteOnExit();

        // ----- act -----------------------------------------------------------
        FileUtil fileUtil = new FileUtil(); // FileUtil extends ContextAwareBase
        fileUtil.copy(srcFile.getAbsolutePath(), destFile.getAbsolutePath());

        // ----- assert ---------------------------------------------------------
        // destination file must now exist
        assertTrue("Destination file should exist after copy", destFile.exists());

        // its content must be identical to the source content
        String copiedContent = new String(Files.readAllBytes(destFile.toPath()), "UTF-8");
        assertEquals("Copied file content must match source", content, copiedContent);
    }
}
