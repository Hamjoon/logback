package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.ListStatusListener;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class Compressor_createMissingTargetDirsIfNecessary_5_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        /* -------------------------------------------------
         * SUCCESS CASE – missing parent directories are created
         * ------------------------------------------------- */
        File baseDir = Files.createTempDirectory("compressorTestSuccess").toFile();
        File targetFile = new File(baseDir, "a/b/c.txt"); // parent does not exist yet
        assertFalse("Pre‑condition: parent must not exist", targetFile.getParentFile().exists());

        Compressor compressor = new Compressor() {
            @Override
            public void compress(File src, File target) throws IOException {
                // No‑op – we only need the concrete class for testing
            }
        };
        ListStatusListener listener = new ListStatusListener();
        compressor.addStatusListener(listener);

        // method under test
        compressor.createMissingTargetDirsIfNecessary(targetFile);

        // verify that the directories were created
        assertTrue("Parent directories should have been created", targetFile.getParentFile().exists());
        assertTrue("Parent must be a directory", targetFile.getParentFile().isDirectory());

        // no error status should have been recorded
        assertTrue("No ErrorStatus expected on success",
                listener.getCopyOfStatusList().stream()
                        .noneMatch(s -> s instanceof ErrorStatus));

        /* -------------------------------------------------
         * FAILURE CASE – parent is a regular file, creation fails
         * ------------------------------------------------- */
        File parentFile = Files.createTempFile("compressorTestFailure", ".txt").toFile();
        File badTarget = new File(parentFile, "subdir/file.txt"); // parentFile is not a directory

        try {
            compressor.createMissingTargetDirsIfNecessary(badTarget);
            fail("Expected RolloverFailure because parent directories cannot be created");
        } catch (RolloverFailure e) {
            // expected path – verify that an ErrorStatus was added
            boolean hasError = listener.getCopyOfStatusList().stream()
                    .anyMatch(s -> s instanceof ErrorStatus &&
                                   s.getMessage().contains("Failed to create parent directories"));
            assertTrue("An ErrorStatus must be recorded when directory creation fails", hasError);
        } finally {
            // clean up temporary files/directories
            parentFile.delete();
            deleteRecursively(baseDir);
        }
    }

    /** Simple recursive delete used for test clean‑up. */
    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) {
                    deleteRecursively(c);
                }
            }
        }
        f.delete();
    }
}
