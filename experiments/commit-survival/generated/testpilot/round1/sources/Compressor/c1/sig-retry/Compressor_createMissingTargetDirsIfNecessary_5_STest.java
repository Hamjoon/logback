package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Compressor_createMissingTargetDirsIfNecessary_5_STest {

    /**
     * Minimal {@link StatusListener} implementation that records all received
     * {@link Status} objects in a list. It mimics the behaviour of Logback's
     * {@code ListStatusListener} which is not available on the class‑path of the
     * kata environment.
     */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            statusList.add(status);
        }

        @Override
        public void addInfo(String msg) {
            // no‑op – not needed for this test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        /* -------------------------------------------------
         * SUCCESS CASE – missing parent directories are created
         * ------------------------------------------------- */
        File baseDir = Files.createTempDirectory("compressorTestSuccess").toFile();
        File targetFile = new File(baseDir, "a/b/c.txt"); // parent does not exist yet
        assertFalse("Pre‑condition: parent must not exist", targetFile.getParentFile().exists());

        // Compressor requires a CompressionMode; GZIP is a sensible default for the test.
        Compressor compressor = new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(File src, File target) throws IOException {
                // No‑op – we only need the concrete class for testing
            }
        };
        RecordingStatusListener listener = new RecordingStatusListener();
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
                                   s.getMessage() != null &&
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
