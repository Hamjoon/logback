package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.*;

public class RenameUtil_renameByCopying_3_STest {

    @Test
    public void testRenameByCopying() throws IOException, RolloverFailure {
        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // Prepare source file with known content
            Path src = tempDir.resolve("source.txt");
            String originalContent = "Logback rename test content";
            Files.write(src, originalContent.getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);

            // Ensure target does not exist yet
            Path target = tempDir.resolve("target.txt");
            assertFalse("Target file should not exist before rename", Files.exists(target));

            // Perform the rename by copying using an instance of RenameUtil
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.renameByCopying(src.toString(), target.toString());

            // Verify that the target file now exists and contains the same data
            assertTrue("Target file should exist after rename", Files.exists(target));
            String copiedContent = new String(Files.readAllBytes(target));
            assertEquals("Content of the target file must match the source",
                    originalContent, copiedContent);

            // Verify that the source file has been removed
            assertFalse("Source file should be deleted after rename", Files.exists(src));
        } finally {
            // Cleanup the temporary directory and any remaining files
            deleteRecursively(tempDir.toFile());
        }
    }

    // Helper method to delete a directory recursively
    private void deleteRecursively(File file) {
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
