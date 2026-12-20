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
        // Create a temporary file name and delete the file so that it does not exist yet.
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        assertTrue("Unable to delete temporary file before test", tempFile.delete());
        assertFalse("Temporary file should not exist before start()", tempFile.exists());

        // Configure the listener to use the temporary file.
        OnFileStatusListener listener = new OnFileStatusListener();
        listener.setFile(tempFile.getAbsolutePath());

        // Invoke the method under test.
        listener.start();

        // After start() the file must have been created.
        assertTrue("File should be created by start()", tempFile.exists());

        // Verify that the internal PrintStream (named 'ps' in the implementation) is non‑null.
        PrintStream ps = (PrintStream) getPrivateField(listener, "ps");
        assertNotNull("PrintStream should be initialised after start()", ps);

        // Clean up: stop the listener (closes the stream) and delete the file.
        listener.stop();
        assertTrue("Unable to delete temporary file after test", tempFile.delete());
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
