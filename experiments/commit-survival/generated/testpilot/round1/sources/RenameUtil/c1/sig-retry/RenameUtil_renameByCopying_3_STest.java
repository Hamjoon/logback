package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;

import static org.junit.Assert.*;

public class RenameUtil_renameByCopying_3_STest {

    @Test
    public void testRenameByCopying() throws Exception {
        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("renameTest");
        try {
            // Prepare source file with known content
            Path src = tempDir.resolve("src.log");
            byte[] content = "sample content".getBytes(StandardCharsets.UTF_8);
            Files.write(src, content);

            // Define target file (must not exist before the operation)
            Path target = tempDir.resolve("target.log");
            assertFalse("Target file should not exist before rename", Files.exists(target));

            // Perform the rename‑by‑copying operation
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.renameByCopying(src.toString(), target.toString());

            // Verify that the target file now exists and contains the same data
            assertTrue("Target file should exist after rename", Files.exists(target));
            byte[] targetContent = Files.readAllBytes(target);
            assertArrayEquals("Target file content must match source", content, targetContent);

            // Verify that the source file has been removed
            assertFalse("Source file should be deleted after rename", Files.exists(src));
        } finally {
            // Clean up the temporary directory and any remaining files
            if (Files.exists(tempDir)) {
                Files.walk(tempDir)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            }
        }
    }
}
