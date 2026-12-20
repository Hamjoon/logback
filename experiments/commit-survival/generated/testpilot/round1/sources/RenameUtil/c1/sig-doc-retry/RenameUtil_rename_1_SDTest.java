package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_SDTest {

    @Test
    public void testRename() throws Exception {
        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // Create source file with some content
            Path srcPath = tempDir.resolve("source.txt");
            Files.write(srcPath, "logback-test".getBytes(StandardCharsets.UTF_8));

            // Define target file path (same directory, different name)
            Path targetPath = tempDir.resolve("target.txt");

            // Ensure pre‑conditions
            assertTrue("Source file must exist before rename", Files.isRegularFile(srcPath));
            assertFalse("Target file must not exist before rename", Files.exists(targetPath));

            // Perform the rename operation using an instance of RenameUtil
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(srcPath.toString(), targetPath.toString());

            // Verify that the source file has been removed
            assertFalse("Source file should be deleted after rename", Files.exists(srcPath));

            // Verify that the target file now exists
            assertTrue("Target file must exist after rename", Files.isRegularFile(targetPath));

            // Verify that the content has been preserved
            String content = new String(Files.readAllBytes(targetPath), StandardCharsets.UTF_8);
            assertEquals("File content must be preserved after rename", "logback-test", content);
        } finally {
            // Cleanup: delete any remaining files and the temporary directory
            try {
                Files.walk(tempDir)
                        .map(Path::toFile)
                        .forEach(File::delete);
            } catch (Exception ignored) {
                // Ignored – test cleanup should not fail the test
            }
        }
    }
}
