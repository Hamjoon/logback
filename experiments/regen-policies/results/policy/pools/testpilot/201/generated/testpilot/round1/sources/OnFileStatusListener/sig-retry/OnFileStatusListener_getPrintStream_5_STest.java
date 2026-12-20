package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Test for the protected {@code getPrintStream()} method of {@link OnFileStatusListener}.
 */
public class OnFileStatusListener_getPrintStream_5_STest {

    /**
     * A concrete subclass that makes the protected {@code getPrintStream()} method visible for testing.
     */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {
        PrintStream exposeGetPrintStream() {
            return super.getPrintStream();
        }
    }

    @Test
    public void testGetPrintStream() throws Exception {
        // Create a temporary file that the listener will write to.
        Path tempPath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // Initialise the listener and point it to the temporary file.
        TestableOnFileStatusListener listener = new TestableOnFileStatusListener();

        // The current version of OnFileStatusListener does not expose a public setter for the file name.
        // Use reflection to set the private 'file' field directly.
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(listener, tempFile.getAbsolutePath());

        // Obtain the PrintStream via the protected method.
        PrintStream ps = listener.exposeGetPrintStream();
        assertNotNull("PrintStream should not be null", ps);

        // Write a known string to the stream and flush it.
        String expected = "JUnit‑Test‑Message";
        ps.print(expected);
        ps.flush();

        // Verify that the content was actually written to the file.
        String actual = new String(Files.readAllBytes(tempPath));
        assertEquals("Content written to the file should match the printed string", expected, actual);
    }
}
