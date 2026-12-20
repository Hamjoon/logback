package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_SBDTest {

    @Test
    public void testRename() throws IOException, RolloverFailure {
        // Create a temporary directory that will be automatically cleaned up by the JVM
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // Create a source file inside the temporary directory
            Path src = Files.createTempFile(tempDir, "source", ".txt");
            Files.write(src, "logback".getBytes());

            // Define the target file (different name, same directory)
            Path target = tempDir.resolve("renamed.txt");

            // Ensure the target does not exist before the operation
            assertFalse("Target file must not exist before rename", Files.exists(target));

            // Perform the rename operation
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(src.toString(), target.toString());

            // Verify that the source file has been moved (no longer exists)
            assertFalse("Source file should be removed after rename", Files.exists(src));

            // Verify that the target file now exists and contains the original content
            assertTrue("Target file should exist after rename", Files.exists(target));
            assertArrayEquals("File content must be preserved after rename",
                    "logback".getBytes(),
                    Files.readAllBytes(target));
        } finally {
            // Cleanup: delete the temporary directory and any remaining files
            // (ignore failures – the OS will clean up on JVM exit)
            try {
                Files.walk(tempDir)
                        .map(Path::toFile)
                        .forEach(java.io.File::delete);
            } catch (Exception ignored) {
            }
        }
    }
}
