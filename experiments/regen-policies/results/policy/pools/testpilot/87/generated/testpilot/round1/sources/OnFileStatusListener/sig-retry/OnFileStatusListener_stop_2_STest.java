package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests the {@link OnFileStatusListener#stop()} method.
 */
public class OnFileStatusListener_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create a temporary file for the listener to write to.
        File tempFile = File.createTempFile("logback-status", ".log");
        tempFile.deleteOnExit();

        // Initialise the listener.
        OnFileStatusListener listener = new OnFileStatusListener();
        // OnFileStatusListener expects a file name (String), not a File object.
        listener.setFile(tempFile.getAbsolutePath());
        listener.start();

        // Verify that the listener is started before we stop it.
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Invoke the method under test.
        listener.stop();

        // After stop() the listener must report not started.
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // Use reflection to ensure internal resources have been cleared.
        Field outputStreamField = OnFileStatusListener.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object outputStream = outputStreamField.get(listener);
        assertNull("outputStream should be null after stop()", outputStream);

        Field writerField = OnFileStatusListener.class.getDeclaredField("writer");
        writerField.setAccessible(true);
        Object writer = writerField.get(listener);
        assertNull("writer should be null after stop()", writer);
    }
}
