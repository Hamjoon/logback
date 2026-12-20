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

public class ResilientFileOutputStream_openNewOutputStream_4_STest {

    @Test
    public void testOpenNewOutputStream() throws IOException {
        // Create a temporary directory that will be automatically cleaned up by the JVM
        Path tempDir = Files.createTempDirectory("rfos-test-");
        // Define a file inside that directory – it does NOT exist yet
        File targetFile = new File(tempDir.toFile(), "test.log");
        assertFalse("Target file should not exist before opening", targetFile.exists());

        // Instantiate the ResilientFileOutputStream (append = false, bufferSize = 0L)
        // The third argument (bufferSize) is required by the constructor in this version of Logback.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(targetFile, false, 0L);

        // Open a new output stream – this is the method under test
        OutputStream os = rfos.openNewOutputStream();

        // Verify that a non‑null stream is returned and that the file has been created
        assertNotNull("openNewOutputStream should return a non‑null OutputStream", os);
        assertTrue("Target file should exist after opening the stream", targetFile.exists());

        // Write a known payload, flush and close the stream
        String payload = "Logback test payload";
        try (OutputStream autoClose = os) {
            autoClose.write(payload.getBytes(StandardCharsets.UTF_8));
            autoClose.flush();
        }

        // Verify that the payload was correctly written to the file
        byte[] fileBytes = Files.readAllBytes(targetFile.toPath());
        String fileContent = new String(fileBytes, StandardCharsets.UTF_8);
        assertEquals("File content should match the payload written", payload, fileContent);
    }
}
