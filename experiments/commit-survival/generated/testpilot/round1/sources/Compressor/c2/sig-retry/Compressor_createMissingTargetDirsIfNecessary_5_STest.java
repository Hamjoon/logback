package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class Compressor_createMissingTargetDirsIfNecessary_5_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Create a temporary directory that will act as the root for the test
        Path tempRoot = Files.createTempDirectory("compressorSuccess");
        // Target file whose parent directories do not exist yet
        File targetFile = new File(tempRoot.toFile(), "level1/level2/file.txt");
        assertFalse("Parent directories should not exist before the call", targetFile.getParentFile().exists());

        // Set up Compressor with a real ContextBase so we can inspect statuses later
        // Compressor requires a CompressionMode; GZIP is a typical choice
        Compressor compressor = new Compressor(CompressionMode.GZIP);
        ContextBase context = new ContextBase();
        compressor.setContext(context);

        // Invoke the method under test – it should create the missing directories
        compressor.createMissingTargetDirsIfNecessary(targetFile);

        // Verify that the directories were created
        assertTrue("Parent directories must be created", targetFile.getParentFile().exists());
        assertTrue("Parent must be a directory", targetFile.getParentFile().isDirectory());

        // ---------- FAILURE CASE ----------
        // Create a regular file that will be used as a *file* parent (cannot be a directory)
        File blockingFile = File.createTempFile("blocking", ".tmp");
        assertTrue("Blocking file must exist", blockingFile.isFile());

        // Attempt to create a child under the blocking file – this must fail
        File impossibleTarget = new File(blockingFile, "subdir/file.txt");
        try {
            compressor.createMissingTargetDirsIfNecessary(impossibleTarget);
            fail("Expected RolloverFailure because parent cannot be turned into a directory");
        } catch (RolloverFailure expected) {
            // Expected exception – nothing to do
        }

        // Verify that an ErrorStatus was recorded in the context
        boolean errorStatusFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus);
        assertTrue("An ErrorStatus should be added to the context on failure", errorStatusFound);
    }
}
