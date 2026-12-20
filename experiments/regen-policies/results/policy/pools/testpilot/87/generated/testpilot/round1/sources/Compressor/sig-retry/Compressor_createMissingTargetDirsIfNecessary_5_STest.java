package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class Compressor_createMissingTargetDirsIfNecessary_5_STest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws IOException {
        // ----- SUCCESS CASE -------------------------------------------------
        // Create a temporary base directory
        Path baseDir = Files.createTempDirectory("compressorTestSuccess");
        baseDir.toFile().deleteOnExit();

        // Target file whose parent directories do not exist yet
        File targetSuccess = new File(baseDir.toFile(), "level1/level2/file.txt");
        // Ensure the parent directories are indeed missing
        assertFalse(targetSuccess.getParentFile().exists());

        // Use an anonymous concrete subclass of Compressor (compress method not needed)
        Compressor compressorSuccess = new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(File inputFile, File outputFile) throws IOException {
                // no‑op for this test
            }
        };

        // Invoke the method under test
        compressorSuccess.createMissingTargetDirsIfNecessary(targetSuccess);

        // Verify that the missing directories have been created
        assertTrue("Parent directories should have been created",
                targetSuccess.getParentFile().exists() && targetSuccess.getParentFile().isDirectory());

        // ----- FAILURE CASE -------------------------------------------------
        // Create a temporary regular file – we will try to create a directory *inside* this file
        Path existingFilePath = Files.createTempFile("compressorTestFailure", ".tmp");
        existingFilePath.toFile().deleteOnExit();

        // Construct a target whose parent is the existing regular file (cannot be a directory)
        File targetFailure = new File(existingFilePath.toFile(), "subdir/file.txt");

        // Use another anonymous subclass to isolate status manager
        Compressor compressorFailure = new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(File inputFile, File outputFile) throws IOException {
                // no‑op for this test
            }
        };

        // Invoke the method – it should swallow the IOException and record an error status
        compressorFailure.createMissingTargetDirsIfNecessary(targetFailure);

        // Retrieve the statuses recorded by the compressor
        List<Status> statuses = compressorFailure.getStatusManager().getCopyOfStatusList();

        // There must be at least one ErrorStatus with the expected message fragment
        boolean foundError = statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Failed to create parent directories"));
        assertTrue("An ErrorStatus should be recorded when parent directories cannot be created", foundError);
    }
}
