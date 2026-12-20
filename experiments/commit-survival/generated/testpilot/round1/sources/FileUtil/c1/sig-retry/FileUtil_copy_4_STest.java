package ch.qos.logback.core.util;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileUtil_copy_4_STest {

    @Test
    public void testCopy() throws IOException {
        // Setup a temporary directory
        Path tempDir = Files.createTempDirectory("fileutil-test-");
        try {
            // Create source file with known content
            Path src = tempDir.resolve("src.txt");
            byte[] content = "Hello Logback!".getBytes(StandardCharsets.UTF_8);
            Files.write(src, content, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

            // Destination file (does not exist yet)
            Path dest = tempDir.resolve("dest.txt");

            // Perform the copy using an instance of FileUtil (copy is non‑static)
            FileUtil fileUtil = new FileUtil();
            fileUtil.copy(src.toString(), dest.toString());

            // Verify destination now exists and has identical content
            assertTrue("Destination file should exist after copy", Files.exists(dest));
            byte[] copiedContent = Files.readAllBytes(dest);
            assertArrayEquals("Copied content must match source content", content, copiedContent);

            // Now verify that copying a non‑existent source throws RolloverFailure
            Path nonExistent = tempDir.resolve("does-not-exist.txt");
            try {
                fileUtil.copy(nonExistent.toString(), dest.toString());
                fail("Expected RolloverFailure when source file does not exist");
            } catch (RolloverFailure e) {
                // Expected exception – optionally verify the message contains the source path
                assertTrue(e.getMessage().contains(nonExistent.toString()));
            }
        } finally {
            // Cleanup temporary files and directory
            try {
                Files.deleteIfExists(tempDir.resolve("src.txt"));
                Files.deleteIfExists(tempDir.resolve("dest.txt"));
                Files.deleteIfExists(tempDir);
            } catch (IOException ignored) {
                // Ignored – test environment will clean up anyway
            }
        }
    }
}
