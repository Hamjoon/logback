package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.Assert.*;

public class RenameUtil_areOnDifferentVolumes_2_SDTest {

    /**
     * Verify that {@link RenameUtil#areOnDifferentVolumes(File, File)} returns {@code false}
     * when both files reside on the same volume (the usual case on a single‑disk test
     * environment). The test creates a temporary directory, creates two distinct files
     * inside that directory and asserts that the method does not consider them to be on
     * different volumes. It also checks that no {@link RolloverFailure} is thrown.
     */
    @Test
    public void testAreOnDifferentVolumes() throws IOException, RolloverFailure {
        // Create a temporary directory that will be automatically cleaned up by the JVM.
        Path tempDir = Files.createTempDirectory("logback-renameutil-test");
        try {
            // Create two regular files inside the same temporary directory.
            Path fileA = Files.createTempFile(tempDir, "fileA", ".log");
            Path fileB = Files.createTempFile(tempDir, "fileB", ".log");

            File srcFile = fileA.toFile();
            File targetFile = fileB.toFile();

            // The method should report that the two files are NOT on different volumes.
            RenameUtil renameUtil = new RenameUtil(); // instance required because the method is non‑static
            boolean result = renameUtil.areOnDifferentVolumes(srcFile, targetFile);

            // On a typical CI / developer machine there is only one filesystem root,
            // therefore the expected result is false.
            assertFalse("Files on the same volume should not be reported as different volumes", result);
        } finally {
            // Clean up the temporary files and directory.
            // (Best‑effort – failures during cleanup are ignored to avoid masking test results.)
            try (Stream<Path> walk = Files.walk(tempDir)) {
                walk.map(Path::toFile)
                    .forEach(File::delete);
            } catch (Exception ignored) {
            }
        }
    }
}
