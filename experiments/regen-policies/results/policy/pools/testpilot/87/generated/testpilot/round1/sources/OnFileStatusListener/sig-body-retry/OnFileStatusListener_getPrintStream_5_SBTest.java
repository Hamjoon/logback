package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link OnFileStatusListener#getPrintStream()}.
 */
public class OnFileStatusListener_getPrintStream_5_SBTest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Create a temporary file that will be used by the listener.
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        tempFile.deleteOnExit();

        // Initialise the listener using the default constructor.
        OnFileStatusListener listener = new OnFileStatusListener();
        // Configure the file that the listener should write to.
        listener.setFile(tempFile);
        // Start the listener so that the PrintStream is created.
        listener.start();

        // The protected method is visible because this test class is in the same package.
        PrintStream ps = listener.getPrintStream();

        // Basic sanity check – the stream must not be null.
        assertNotNull("PrintStream should not be null", ps);

        // Write a known message to the stream and flush it.
        String testMessage = "JUnit4‑OnFileStatusListener‑test";
        ps.println(testMessage);
        ps.flush();

        // Verify that the message actually made it to the file.
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertThat("File should contain the written message", fileContent, Matchers.containsString(testMessage));

        // Subsequent calls must return the same PrintStream instance.
        assertSame("Subsequent calls must return the same PrintStream", ps, listener.getPrintStream());

        // Clean up.
        listener.stop();
    }
}
