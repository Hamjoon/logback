package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link RenameUtil#rename(String, String)}.
 * The test covers:
 * <ul>
 *   <li>successful rename of an existing file</li>
 *   <li>the no‑op case when source and target are identical</li>
 *   <li>the error case when the source file does not exist</li>
 * </ul>
 */
public class RenameUtil_rename_1_SBDTest {

    @Test
    public void testRename() throws IOException {
        // -----------------------------------------------------------------
        // 1. Successful rename
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("renameTest");
        try {
            // create source file
            Path src = Files.createFile(tempDir.resolve("source.txt"));
            Files.write(src, "logback".getBytes());

            // define target file (different name, same directory)
            Path target = tempDir.resolve("target.txt");

            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(src.toString(), target.toString());

            // after rename source must be gone and target must exist with same content
            assertFalse("Source file should have been renamed away", Files.exists(src));
            assertTrue("Target file should exist after rename", Files.exists(target));
            assertArrayEquals("File content must be preserved", "logback".getBytes(),
                    Files.readAllBytes(target));
        } finally {
            // clean up any leftovers
            deleteRecursively(tempDir.toFile());
        }

        // -----------------------------------------------------------------
        // 2. No‑op when source and target are the same
        // -----------------------------------------------------------------
        Path sameFile = Files.createTempFile("same", ".txt");
        try {
            Files.write(sameFile, "same".getBytes());

            RenameUtil renameUtil = new RenameUtil();
            // should not throw and should leave the file untouched
            renameUtil.rename(sameFile.toString(), sameFile.toString());

            assertTrue("File must still exist after no‑op rename", Files.exists(sameFile));
            assertArrayEquals("File content must be unchanged", "same".getBytes(),
                    Files.readAllBytes(sameFile));
        } finally {
            deleteRecursively(sameFile.toFile());
        }

        // -----------------------------------------------------------------
        // 3. Failure when source does not exist
        // -----------------------------------------------------------------
        Path nonExistent = tempDir.resolve("doesNotExist.txt");
        RenameUtil renameUtil = new RenameUtil();
        try {
            renameUtil.rename(nonExistent.toString(), nonExistent.toString() + ".bak");
            fail("Expected RolloverFailure because source file does not exist");
        } catch (RolloverFailure e) {
            // expected exception – verify its message contains the missing file name
            assertTrue(e.getMessage().contains("doesNotExist.txt"));
        }
    }

    /** Utility to delete a directory tree recursively. */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
