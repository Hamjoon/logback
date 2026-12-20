package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@link OnFileStatusListener#start()} method.
 * <p>
 * The test verifies that when a filename is supplied the listener
 * successfully opens the file, creates a {@code PrintStream}, and
 * reports itself as started.
 * </p>
 */
public class OnFileStatusListener_start_1_SBTest {

    @Test
    public void testStart() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Create a temporary file that will be used by the listener.
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // Delete it so that the listener will create a new file (append mode).
        assertTrue(tempFile.delete());

        // Instantiate the listener.
        OnFileStatusListener listener = new OnFileStatusListener();

        // Inject the filename via reflection (the field is package‑private in Logback).
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        filenameField.set(listener, tempFile.getAbsolutePath());

        // Invoke the method under test.
        listener.start();

        // ---- Assertions -----------------------------------------------------

        // The listener should be marked as started (inherited from StatusListenerBase).
        assertTrue("Listener should be started after start()", listener.isStarted());

        // The internal PrintStream (ps) must have been created.
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        Object ps = psField.get(listener);
        assertNotNull("PrintStream (ps) should be non‑null after start()", ps);

        // The file should now exist and be writable.
        assertTrue("The log file should exist after start()", tempFile.exists());
        assertTrue("The log file should be writable after start()", tempFile.canWrite());

        // Clean up: close the PrintStream and delete the temporary file.
        // (We use reflection again to close the stream safely.)
        if (ps instanceof java.io.PrintStream) {
            ((java.io.PrintStream) ps).close();
        }
        assertTrue("Temporary file should be deletable", tempFile.delete());
    }
}
