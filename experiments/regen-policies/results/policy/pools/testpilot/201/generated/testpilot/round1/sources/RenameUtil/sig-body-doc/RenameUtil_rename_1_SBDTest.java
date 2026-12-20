package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link RenameUtil#rename(String, String)}.
 */
public class RenameUtil_rename_1_SBDTest {

    @Test
    public void testRename() throws IOException {
        // ----- Setup a temporary directory -----
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // ----- 1. Normal rename (src != target) -----
            Path srcPath = Files.createTempFile(tempDir, "src", ".txt");
            Files.write(srcPath, "sample".getBytes());
            Path targetPath = tempDir.resolve("renamed.txt");

            RenameUtil renameUtil = new RenameUtil(); // inherits ContextAwareBase
            renameUtil.rename(srcPath.toString(), targetPath.toString());

            // After rename, source should not exist and target should contain the data
            assertFalse("Source file should have been moved", Files.exists(srcPath));
            assertTrue("Target file should exist after rename", Files.exists(targetPath));
            assertEquals("File content must be preserved",
                    "sample",
                    new String(Files.readAllBytes(targetPath)));

            // ----- 2. Same source and target (no‑op) -----
            // Re‑create the file to test the no‑op path
            Files.write(targetPath, "again".getBytes());
            renameUtil.rename(targetPath.toString(), targetPath.toString());
            // File must still exist and be unchanged
            assertTrue("File should still exist after no‑op rename", Files.exists(targetPath));
            assertEquals("File content must be unchanged after no‑op rename",
                    "again",
                    new String(Files.readAllBytes(targetPath)));

            // ----- 3. Source does not exist (expect RolloverFailure) -----
            String nonExistent = tempDir.resolve("doesNotExist.txt").toString();
            try {
                renameUtil.rename(nonExistent, targetPath.toString());
                fail("Expected RolloverFailure when source file does not exist");
            } catch (RolloverFailure e) {
                // Expected exception – verify the message contains the missing file name
                assertTrue(e.getMessage().contains("doesNotExist.txt"));
            }
        } finally {
            // ----- Cleanup -----
            // Recursively delete the temporary directory
            deleteRecursively(tempDir.toFile());
        }
    }

    // Helper to delete a directory tree
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
