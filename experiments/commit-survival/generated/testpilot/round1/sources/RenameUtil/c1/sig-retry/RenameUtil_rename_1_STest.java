package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class RenameUtil_rename_1_STest {

    @Test
    public void testRename() throws IOException {
        // ----- Setup: create a temporary source file with some content -----
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            Path srcPath = tempDir.resolve("source.txt");
            Files.write(srcPath, "logback".getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            File srcFile = srcPath.toFile();
            assertTrue("source file must exist before rename", srcFile.exists());

            // ----- Define target path (does not exist yet) -----
            Path targetPath = tempDir.resolve("target.txt");
            File targetFile = targetPath.toFile();
            assertFalse("target file must not exist before rename", targetFile.exists());

            // ----- Exercise: perform a successful rename -----
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(srcFile.getAbsolutePath(), targetFile.getAbsolutePath());

            // ----- Verify: source no longer exists, target exists with same content -----
            assertFalse("source file should be gone after rename", srcFile.exists());
            assertTrue("target file should exist after rename", targetFile.exists());

            byte[] targetContent = Files.readAllBytes(targetPath);
            assertArrayEquals("content must be preserved after rename",
                    "logback".getBytes(), targetContent);

            // ----- Exercise: attempt to rename a non‑existent source (should fail) -----
            String nonExistent = tempDir.resolve("doesNotExist.txt").toString();
            try {
                renameUtil.rename(nonExistent, targetFile.getAbsolutePath());
                fail("Expected RolloverFailure when source does not exist");
            } catch (RolloverFailure e) {
                // Expected exception – verify message contains source name
                assertTrue("exception message should mention source file",
                        e.getMessage().contains("doesNotExist.txt"));
            }

        } finally {
            // ----- Cleanup: delete temporary files/directories -----
            // Delete both files if they exist, then the temp directory
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                 .forEach(File::delete);
        }
    }
}
