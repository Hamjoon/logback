package ch.qos.logback.core.util;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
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
            byte[] content = "Hello Logback!".getBytes("UTF-8");
            Files.write(src, content, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

            // Destination file (does not exist yet)
            Path dest = tempDir.resolve("dest.txt");

            // Instance of FileUtil (copy is an instance method in this version)
            FileUtil fileUtil = new FileUtil();

            // ---- Positive case: successful copy ----
            fileUtil.copy(src.toString(), dest.toString());

            // Verify destination exists and content matches source
            assertTrue("Destination file should exist after copy", Files.exists(dest));
            byte[] copiedContent = Files.readAllBytes(dest);
            assertArrayEquals("Copied content must be identical to source", content, copiedContent);

            // ---- Negative case: source does not exist ----
            Path nonExistent = tempDir.resolve("no-such-file.txt");
            try {
                fileUtil.copy(nonExistent.toString(), dest.toString());
                fail("Expected RolloverFailure when copying from a non‑existent source");
            } catch (RolloverFailure e) {
                // Expected exception – optionally verify the message contains the source path
                assertNotNull("Exception message should not be null", e.getMessage());
                assertTrue("Exception message should mention the missing source file",
                        e.getMessage().contains(nonExistent.toString()));
            }
        } finally {
            // Cleanup temporary files and directory
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parent
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
