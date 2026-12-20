package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtil_createMissingTargetDirsIfNecessary_4_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        // ---------- SUCCESS CASE ----------
        // Create a temporary base directory
        File baseDir = Files.createTempDirectory("logback-test-success").toFile();
        // Target file whose parent directories do not exist yet
        File targetFile = new File(baseDir, "level1/level2/level3/log.txt");
        // Sanity check: parent directories are absent
        assertFalse("Parent directories should not exist before the call", targetFile.getParentFile().exists());

        // Invoke the method under test using an instance of RenameUtil
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.createMissingTargetDirsIfNecessary(targetFile);

        // Verify that the missing directories have been created
        assertTrue("Parent directories should have been created", targetFile.getParentFile().exists());
        assertTrue("Parent should be a directory", targetFile.getParentFile().isDirectory());

        // ---------- FAILURE CASE ----------
        // Create a regular file that will later be used as a “directory”
        File blockingFile = new File(baseDir, "blockingFile");
        assertTrue("Unable to create a regular file for the failure scenario", blockingFile.createNewFile());

        // Attempt to create a sub‑directory under the regular file – this must fail
        File impossibleTarget = new File(blockingFile, "subdir/log.txt");
        try {
            renameUtil.createMissingTargetDirsIfNecessary(impossibleTarget);
            fail("Expected RolloverFailure because a parent component is a regular file");
        } catch (RolloverFailure expected) {
            // Expected exception – test passes
            assertNotNull("Exception message should be present", expected.getMessage());
        } finally {
            // Cleanup the temporary files/directories created for the test
            deleteRecursively(baseDir);
        }
    }

    // Helper to delete a directory tree recursively
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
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
