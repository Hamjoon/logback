package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link OnFileStatusListener#start()} method.
 */
public class OnFileStatusListener_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create a temporary file that will be used by the listener.
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        // Ensure the file is deleted when the JVM exits.
        tempFile.deleteOnExit();

        // Instantiate the listener and configure it to write to the temporary file.
        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFile(tempFile.getAbsolutePath());

        // Before start the listener must not be started.
        assertFalse("Listener should not be started before start()", listener.isStarted());

        // Invoke start().
        listener.start();

        // After start the listener must report that it is started.
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Verify that the internal PrintStream (ps) has been created.
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        Object psObj = psField.get(listener);
        assertNotNull("PrintStream (ps) should be non‑null after start()", psObj);
        assertTrue("ps should be an instance of PrintStream", psObj instanceof PrintStream);

        // The file should now exist and be writable.
        assertTrue("Log file should exist after start()", tempFile.exists());
        assertTrue("Log file should be writable after start()", tempFile.canWrite());

        // Clean up: stop the listener and close the stream.
        listener.stop();
        ((PrintStream) psObj).close();
    }
}
