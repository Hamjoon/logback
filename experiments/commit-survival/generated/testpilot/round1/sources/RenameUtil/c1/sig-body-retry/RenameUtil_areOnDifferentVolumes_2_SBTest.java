package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link RenameUtil#areOnDifferentVolumes(File, File)}.
 * The test covers the normal path (both files on the same file store) and the
 * error‑handling path where the target's parent directory does not exist.
 */
public class RenameUtil_areOnDifferentVolumes_2_SBTest {

    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // ----- Setup: create a temporary directory that definitely exists -----
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // 1) Normal case: src and target are on the same file store.
            File srcFile = Files.createFile(tempDir.resolve("src.log")).toFile();
            File targetFile = tempDir.resolve("target.log").toFile(); // parent exists

            // The method should return FALSE because both files reside on the same volume.
            RenameUtil renameUtil = new RenameUtil();
            Boolean resultSameVolume = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
            assertThat("Files on the same volume should not be reported as different",
                    resultSameVolume, is(Boolean.FALSE));

            // 2) Edge case: target's parent directory does NOT exist.
            File nonExistingParentTarget = tempDir.resolve("nonexistent/sub/target.log").toFile();
            // Ensure the parent really does not exist.
            assertFalse("Parent directory must not exist for this part of the test",
                    nonExistingParentTarget.getAbsoluteFile().getParentFile().exists());

            // The method should return null and log a warning internally.
            Boolean resultMissingParent = renameUtil.areOnDifferentVolumes(srcFile, nonExistingParentTarget);
            assertThat("When the target's parent does not exist the method should return null",
                    resultMissingParent, is(nullValue()));
        } finally {
            // Cleanup the temporary directory recursively.
            deleteRecursively(tempDir.toFile());
        }
    }

    // Helper to delete a directory tree.
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
