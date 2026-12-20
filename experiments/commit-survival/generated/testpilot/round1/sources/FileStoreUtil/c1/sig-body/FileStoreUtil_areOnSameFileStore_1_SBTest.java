package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileStoreUtil#areOnSameFileStore(File, File)}.
 * The test verifies the normal case (two existing files on the same file store)
 * and the error case when one of the files does not exist.
 */
public class FileStoreUtil_areOnSameFileStore_1_SBTest {

    @Test
    public void testAreOnSameFileStore() throws IOException, RolloverFailure {
        // ----- normal case: two existing temporary files -----
        Path tempPath1 = Files.createTempFile("fsutil-test-", ".tmp");
        Path tempPath2 = Files.createTempFile("fsutil-test-", ".tmp");
        File file1 = tempPath1.toFile();
        File file2 = tempPath2.toFile();

        try {
            // Both files exist and are on the same underlying file store (the default temp directory)
            boolean sameStore = FileStoreUtil.areOnSameFileStore(file1, file2);
            assertTrue("Two temporary files should be on the same file store", sameStore);
        } finally {
            // Clean up the temporary files
            Files.deleteIfExists(tempPath1);
            Files.deleteIfExists(tempPath2);
        }

        // ----- error case: one of the files does not exist -----
        Path existingPath = Files.createTempFile("fsutil-test-", ".tmp");
        File existingFile = existingPath.toFile();
        File nonExistingFile = new File(existingFile.getParentFile(),
                "non‑existent‑" + System.nanoTime() + ".tmp");

        try {
            // The method should throw IllegalArgumentException because the second file does not exist
            try {
                FileStoreUtil.areOnSameFileStore(existingFile, nonExistingFile);
                fail("Expected IllegalArgumentException for a non‑existent file");
            } catch (IllegalArgumentException e) {
                assertThat(e.getMessage(),
                        Matchers.containsString("does not exist"));
            }
        } finally {
            Files.deleteIfExists(existingPath);
        }
    }
}
