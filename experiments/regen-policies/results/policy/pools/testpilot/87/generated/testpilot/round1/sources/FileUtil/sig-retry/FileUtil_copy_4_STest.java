package ch.qos.logback.core.util;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;

public class FileUtil_copy_4_STest {

    @Test
    public void testCopy() throws Exception {
        // ----- Setup: create a temporary source file with known content -----
        Path srcPath = Files.createTempFile("fileutil-src-", ".txt");
        Path destPath = Files.createTempFile("fileutil-dest-", ".txt");
        // Ensure the destination file is deleted so that copy creates a new one
        Files.deleteIfExists(destPath);

        String content = "Logback test content – 1234567890\nSecond line.";
        Files.write(srcPath, content.getBytes("UTF-8"));

        // ----- Exercise: invoke the method under test -----
        FileUtil fileUtil = new FileUtil();               // <-- instantiate FileUtil
        fileUtil.copy(srcPath.toString(), destPath.toString());

        // ----- Verify: destination file now exists and contains the same bytes -----
        assertTrue("Destination file should exist after copy", Files.exists(destPath));
        byte[] copiedBytes = Files.readAllBytes(destPath);
        assertArrayEquals("Copied content must match source content",
                content.getBytes("UTF-8"), copiedBytes);

        // ----- Verify: source file remains unchanged -----
        byte[] srcBytes = Files.readAllBytes(srcPath);
        assertArrayEquals("Source content must remain unchanged", content.getBytes("UTF-8"), srcBytes);

        // ----- Negative scenario: copying from a non‑existent source should throw RolloverFailure -----
        Path nonExistent = Paths.get(srcPath.toString() + "-does-not-exist");
        try {
            fileUtil.copy(nonExistent.toString(), destPath.toString());
            fail("Expected RolloverFailure when source file does not exist");
        } catch (RolloverFailure e) {
            // expected exception
            assertNotNull(e.getMessage());
        } finally {
            // ----- Cleanup -----
            Files.deleteIfExists(srcPath);
            Files.deleteIfExists(destPath);
        }
    }
}
