package ch.qos.logback.core.util;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#copy(String, String)}.
 */
public class FileUtil_copy_4_STest {

    @Test
    public void testCopy() throws IOException {
        // ----- arrange: create a source file with known content -----
        Path src = Files.createTempFile("logback-src-", ".txt");
        String content = "Hello Logback!";
        Files.write(src, content.getBytes(StandardCharsets.UTF_8));

        // ----- arrange: create a destination path (file may not exist yet) -----
        Path dest = Files.createTempFile("logback-dest-", ".txt");
        // delete the empty file so that copy creates it anew (also tests overwrite)
        Files.deleteIfExists(dest);

        // FileUtil's copy method is an instance method, so we need an instance.
        FileUtil fileUtil = new FileUtil();

        try {
            // ----- act: perform the copy -----
            fileUtil.copy(src.toString(), dest.toString());

            // ----- assert: destination exists and content matches source -----
            assertTrue("Destination file should exist after copy", Files.exists(dest));
            String copied = new String(Files.readAllBytes(dest), StandardCharsets.UTF_8);
            assertEquals("Copied content must be identical to source", content, copied);

            // ----- act & assert: copying from a non‑existent source must fail -----
            Path nonExistent = src.resolveSibling("nonexistent-" + System.nanoTime() + ".txt");
            try {
                fileUtil.copy(nonExistent.toString(), dest.toString());
                fail("Expected RolloverFailure when source file does not exist");
            } catch (RolloverFailure expected) {
                // expected exception – test passes
                assertNotNull("Exception message should be present", expected.getMessage());
            }
        } finally {
            // ----- cleanup temporary files -----
            Files.deleteIfExists(src);
            Files.deleteIfExists(dest);
        }
    }
}
