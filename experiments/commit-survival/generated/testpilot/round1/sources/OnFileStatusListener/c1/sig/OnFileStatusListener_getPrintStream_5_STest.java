package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Tests the protected {@code getPrintStream()} method of {@link OnFileStatusListener}.
 */
public class OnFileStatusListener_getPrintStream_5_STest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Create a temporary file that will receive the status output
        Path tempFilePath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        File tempFile = tempFilePath.toFile();
        tempFile.deleteOnExit();

        // Configure the listener to write to the temporary file
        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFile(tempFile.getAbsolutePath());
        listener.setAppend(false);

        // Start the listener – this should initialise the PrintStream
        listener.start();

        // Obtain the PrintStream via the protected method (accessible because the test is in the same package)
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should be initialised after start()", ps);

        // Write a known message and flush
        String testMessage = "JUnit‑Test‑Message‑12345";
        ps.println(testMessage);
        ps.flush();

        // Stop the listener to close the underlying stream
        listener.stop();

        // Verify that the message was actually written to the file
        List<String> lines = Files.readAllLines(tempFilePath);
        String fileContent = String.join("\n", lines);
        assertThat("File should contain the test message", fileContent, Matchers.containsString(testMessage));

        // After stop(), getPrintStream() should return null (implementation detail)
        assertNull("PrintStream should be null after stop()", listener.getPrintStream());
    }
}
