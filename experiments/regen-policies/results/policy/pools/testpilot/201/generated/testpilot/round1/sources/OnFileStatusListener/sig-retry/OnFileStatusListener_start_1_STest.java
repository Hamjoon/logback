package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Test for {@link OnFileStatusListener#start()}.
 * <p>
 * The test verifies that:
 * <ul>
 *   <li>The listener reports being started after {@code start()}.</li>
 *   <li>A file is created at the configured location.</li>
 *   <li>An internal {@code OutputStream} is instantiated (checked via reflection).</li>
 * </ul>
 * The test cleans up the temporary file and stops the listener afterwards.
 */
public class OnFileStatusListener_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create a temporary file path (the file itself does not need to exist yet)
        Path tempPath = Files.createTempFile("OnFileStatusListenerTest", ".log");
        // Delete the file so that start() will create it anew
        Files.deleteIfExists(tempPath);
        File tempFile = tempPath.toFile();

        // Prepare the listener
        OnFileStatusListener listener = new OnFileStatusListener();

        // The current version of OnFileStatusListener does not expose public setters for
        // the file name and the append flag.  Use reflection to set the private fields
        // directly so that start() can work with the expected configuration.
        Field fileField = OnFileStatusListener.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(listener, tempFile.getAbsolutePath());

        Field appendField = OnFileStatusListener.class.getDeclaredField("append");
        appendField.setAccessible(true);
        appendField.setBoolean(listener, false); // ensure a fresh file is created

        // Preconditions
        assertFalse("Listener should not be started before start()", listener.isStarted());
        assertFalse("File should not exist before start()", tempFile.exists());

        // Invoke the method under test
        listener.start();

        // Verify that the listener reports being started
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Verify that the file has been created
        assertTrue("File should exist after start()", tempFile.exists());
        assertThat("File should be a regular file", tempFile.isFile(), Matchers.is(true));

        // Use reflection to ensure the internal OutputStream was created
        Field osField = OnFileStatusListener.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        Object osObj = osField.get(listener);
        assertNotNull("Internal outputStream should be non‑null after start()", osObj);
        assertTrue("Internal outputStream should be an instance of OutputStream",
                osObj instanceof OutputStream);

        // Clean up: stop the listener and delete the temporary file
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // Close the stream if it is still open (defensive)
        if (osObj != null) {
            ((OutputStream) osObj).close();
        }
        Files.deleteIfExists(tempPath);
    }
}
