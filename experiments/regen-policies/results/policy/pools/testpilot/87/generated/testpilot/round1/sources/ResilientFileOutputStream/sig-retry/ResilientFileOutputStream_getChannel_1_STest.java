package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ResilientFileOutputStream_getChannel_1_STest {

    @Test
    public void testGetChannel() throws Exception {
        // create a temporary file that will be deleted after the test
        File tempFile = File.createTempFile("rfos_test", ".log");
        tempFile.deleteOnExit();

        // instantiate the ResilientFileOutputStream (non‑append, non‑prudent mode)
        // The third argument is the buffer size (long). Using 0L disables buffering.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // 1️⃣ The channel must be non‑null and open right after construction
            assertNotNull("Channel should be non‑null after construction", rfos.getChannel());
            assertTrue("Channel should be open after construction", rfos.getChannel().isOpen());

            // 2️⃣ Write a known payload and flush it
            byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);
            rfos.write(payload);
            rfos.flush();

            // 3️⃣ Force the channel to ensure data is persisted
            rfos.getChannel().force(true);

            // 4️⃣ Close the stream – after closing the channel should be cleared (null)
            rfos.close();
            assertNull("Channel should be null after close()", rfos.getChannel());

            // 5️⃣ Verify that the file actually contains the written payload
            String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
            assertEquals("File content must match the written payload", "logback-test", fileContent);
        } finally {
            // Defensive cleanup in case the test fails before close()
            try {
                rfos.close();
            } catch (Exception ignored) {
            }
            tempFile.delete();
        }
    }
}
