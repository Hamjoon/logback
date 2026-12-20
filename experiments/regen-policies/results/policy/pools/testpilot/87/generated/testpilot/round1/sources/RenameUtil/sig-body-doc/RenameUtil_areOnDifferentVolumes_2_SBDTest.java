package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SBDTest {

    @Test
    public void testAreOnDifferentVolumes() throws Exception {
        // Create a temporary directory that will serve as the common volume
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // Source file inside the temporary directory
            File srcFile = Files.createTempFile(tempDir, "src", ".log").toFile();

            // Target file in a sub‑directory of the same temporary directory
            Path subDir = Files.createDirectory(tempDir.resolve("sub"));
            File targetFile = new File(subDir.toFile(), "target.log");

            // Ensure the parent directory of the target exists (it does, we just created it)
            assertTrue("Parent of target must exist", targetFile.getParentFile().exists());

            // Invoke the method under test
            RenameUtil renameUtil = new RenameUtil();
            Boolean result = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

            // Since both files reside on the same file store, the method should return false
            assertNotNull("Result must not be null", result);
            assertFalse("Files on the same volume should not be reported as different", result);
        } finally {
            // Clean up the temporary directory recursively
            deleteRecursively(tempDir.toFile());
        }
    }

    // Helper to delete a directory tree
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
