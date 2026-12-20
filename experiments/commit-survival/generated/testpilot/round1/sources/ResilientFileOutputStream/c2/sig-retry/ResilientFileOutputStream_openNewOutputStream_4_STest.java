package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code openNewOutputStream()} method of {@link ResilientFileOutputStream}.
 * The test creates a temporary file, opens a new output stream via the method,
 * writes a known byte sequence, closes the stream and finally verifies that the
 * file contains exactly the written data.
 */
public class ResilientFileOutputStream_openNewOutputStream_4_STest {

    @Test
    public void testOpenNewOutputStream() throws IOException {
        // 1. Create a temporary file path (the file itself does not exist yet)
        Path tempPath = Files.createTempFile("rfos-test-", ".log");
        // Delete the file so that ResilientFileOutputStream will create it anew
        Files.deleteIfExists(tempPath);
        File tempFile = tempPath.toFile();

        // Ensure the file truly does not exist before the test
        assertFalse("Temp file should not exist before opening stream", tempFile.exists());

        // 2. Instantiate the ResilientFileOutputStream with the temporary file path.
        //    The constructor requires (File file, boolean append, long bufferSize).
        //    We use 'false' for append and a typical buffer size of 8192 bytes.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192L);

        // 3. Open a new output stream using the method under test
        OutputStream os = rfos.openNewOutputStream();

        // 4. Write a known payload
        String payload = "Hello‑ResilientFileOutputStream!";
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        os.write(bytes);
        os.flush();
        os.close();

        // 5. Verify that the file now exists and contains exactly the payload
        assertTrue("Temp file should exist after writing", tempFile.exists());
        byte[] readBack = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File content should match the written payload", bytes, readBack);

        // 6. Clean up
        Files.deleteIfExists(tempFile.toPath());
    }
}
