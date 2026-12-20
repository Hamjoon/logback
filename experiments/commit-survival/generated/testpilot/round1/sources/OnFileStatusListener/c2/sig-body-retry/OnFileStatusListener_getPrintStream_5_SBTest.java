package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the protected {@code getPrintStream()} method of {@link OnFileStatusListener}.
 *
 * The original test used {@code listener.setFile(...)} which is not present in the
 * version of Logback bundled with the kata.  To keep the test independent of the
 * exact API we set the underlying {@code file} field via reflection.
 */
public class OnFileStatusListener_getPrintStream_5_SBTest {

    @Test
    public void testGetPrintStream() throws Exception {
        // Create a temporary file that the listener will write to.
        Path tempFile = Files.createTempFile("status-test", ".log");
        tempFile.toFile().deleteOnExit();

        // Initialise the listener and point it at the temporary file.
        OnFileStatusListener listener = new OnFileStatusListener();

        // The public setter for the file name is not available in this Logback version,
        // so we set the private field directly via reflection.
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(listener, tempFile.toString());

        // Start the listener – this opens the file and creates the PrintStream.
        listener.start();

        // Access the protected method (allowed because we are in the same package).
        PrintStream ps = listener.getPrintStream();
        assertNotNull("PrintStream should be non‑null after listener.start()", ps);

        // Write a known message and flush.
        String expectedMessage = "HelloStatusListener";
        ps.print(expectedMessage);
        ps.flush();

        // Stop the listener to close the underlying stream.
        listener.stop();

        // Verify that the file contains the message we wrote.
        String fileContent = new String(Files.readAllBytes(tempFile), StandardCharsets.UTF_8);
        assertThat("File should contain the message written via getPrintStream()",
                   fileContent, Matchers.containsString(expectedMessage));
    }
}
