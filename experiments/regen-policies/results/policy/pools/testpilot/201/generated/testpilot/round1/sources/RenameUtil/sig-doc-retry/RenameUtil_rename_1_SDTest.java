package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

import static org.junit.Assert.*;

public class RenameUtil_rename_1_SDTest {

    @Test
    public void testRename() throws IOException, RolloverFailure {
        // Create a temporary directory to hold our test files
        Path tempDir = Files.createTempDirectory("renameUtilTest");
        try {
            // ---------- Scenario 1: normal rename ----------
            // Create source file with known content
            Path srcPath = tempDir.resolve("source.txt");
            String content = "Logback rename test content";
            Files.write(srcPath, content.getBytes(StandardCharsets.UTF_8));

            // Define target file path (same directory, different name)
            Path targetPath = tempDir.resolve("target.txt");

            // Ensure target does not exist before rename
            assertFalse(Files.exists(targetPath));

            // Perform rename using an instance of RenameUtil (the method is non‑static)
            RenameUtil renameUtil = new RenameUtil();
            renameUtil.rename(srcPath.toString(), targetPath.toString());

            // Verify that source has been removed and target now exists with same content
            assertFalse("Source file should be deleted after rename", Files.exists(srcPath));
            assertTrue("Target file should exist after rename", Files.exists(targetPath));
            String readBack = new String(Files.readAllBytes(targetPath), StandardCharsets.UTF_8);
            assertEquals("File content must be preserved after rename", content, readBack);

            // ---------- Scenario 2: source does not exist ----------
            // Delete the target file to clean up for the next scenario
            Files.deleteIfExists(targetPath);
            assertFalse(Files.exists(targetPath));

            // Attempt to rename a non‑existent file; should be a no‑op and not throw
            String nonExistentSrc = tempDir.resolve("doesNotExist.txt").toString();
            String anyTarget = tempDir.resolve("anyTarget.txt").toString();
            renameUtil.rename(nonExistentSrc, anyTarget);

            // Ensure that no new file was created
            assertFalse(Files.exists(Paths.get(anyTarget)));
        } finally {
            // Clean up the temporary directory recursively
            try (Stream<Path> walk = Files.walk(tempDir)) {
                walk.sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
            }
        }
    }
}
