package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.CompressionMode;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusManagerImpl;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.util.List;

/**
 * This test verifies that {@link Compressor#createMissingTargetDirsIfNecessary(File)}
 * records an {@link ErrorStatus} when the creation of missing parent directories fails.
 *
 * The test does not rely on PowerMock or any static‑mocking framework. Instead it creates
 * a read‑only directory so that {@link FileUtil#createMissingParentDirectories(File)} returns
 * {@code false}.
 */
public class Compressor_createMissingTargetDirsIfNecessary_5_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a target file whose parent directories cannot be created
        // -----------------------------------------------------------------
        // Base temporary directory (guaranteed to be writable)
        File tmpBase = new File(System.getProperty("java.io.tmpdir"));
        // Create a sub‑directory that we will make read‑only
        File readOnlyDir = new File(tmpBase, "logback-test-readonly-" + System.nanoTime());
        assertTrue("Failed to create read‑only base directory", readOnlyDir.mkdirs());
        // Make the directory read‑only so that any attempt to create sub‑dirs fails
        assertTrue("Could not set directory to read‑only", readOnlyDir.setWritable(false, false));

        // Target file inside a non‑existent sub‑directory of the read‑only dir
        File targetFile = new File(readOnlyDir, "does/not/exist/target.log");

        // -----------------------------------------------------------------
        // Create a concrete Compressor instance (the abstract class requires a mode)
        // -----------------------------------------------------------------
        Compressor compressor = new Compressor(CompressionMode.GZ) {
            @Override
            public void compress(File src, File target) {
                // No‑op – not needed for this test
            }
        };

        // Attach a simple StatusManager implementation to capture statuses
        ContextBase context = new ContextBase();
        StatusManager statusManager = new StatusManagerImpl();
        context.setStatusManager(statusManager);
        compressor.setContext(context);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        compressor.createMissingTargetDirsIfNecessary(targetFile);

        // -----------------------------------------------------------------
        // Assert – an ErrorStatus should have been recorded
        // -----------------------------------------------------------------
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statuses.size());
        assertTrue("Recorded status should be an ErrorStatus", statuses.get(0) instanceof ErrorStatus);
        assertThat(statuses.get(0).getMessage(),
                Matchers.containsString(targetFile.getAbsolutePath()));

        // -----------------------------------------------------------------
        // Clean‑up – restore write permission so the temporary directory can be deleted
        // -----------------------------------------------------------------
        readOnlyDir.setWritable(true, false);
        // (Deletion is not strictly required for the test to pass, but it keeps the
        //  temporary area tidy when the test suite is run repeatedly.)
        deleteRecursively(readOnlyDir);
    }

    /** Utility method to delete a directory tree. */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
