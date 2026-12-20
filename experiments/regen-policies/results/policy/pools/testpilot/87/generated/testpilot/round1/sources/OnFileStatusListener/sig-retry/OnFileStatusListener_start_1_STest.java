package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link OnFileStatusListener#start()} method.
 *
 * The original test used {@code listener.setFile(...)} which is not present in the
 * version of Logback bundled with the kata.  To keep the test independent of the
 * exact public API we set the private {@code file} field via reflection.
 */
public class OnFileStatusListener_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a temporary file name and make sure the file does not exist.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        assertTrue("Unable to delete temporary file before test", tempFile.delete());
        assertFalse("Temporary file should not exist before start()", tempFile.exists());

        // --------------------------------------------------------------------
        // 2. Create the listener and inject the file name via reflection.
        // --------------------------------------------------------------------
        OnFileStatusListener listener = new OnFileStatusListener();
        setPrivateField(listener, "file", tempFile.getAbsolutePath());

        // --------------------------------------------------------------------
        // 3. Call the method under test.
        // --------------------------------------------------------------------
        listener.start();

        // --------------------------------------------------------------------
        // 4. Verify that the file has been created.
        // --------------------------------------------------------------------
        assertTrue("File should be created by start()", tempFile.exists());

        // --------------------------------------------------------------------
        // 5. Verify that the internal PrintStream (named 'ps' in the implementation)
        //    has been initialised.
        // --------------------------------------------------------------------
        PrintStream ps = (PrintStream) getPrivateField(listener, "ps");
        assertNotNull("PrintStream should be initialised after start()", ps);

        // --------------------------------------------------------------------
        // 6. Clean‑up: stop the listener (closes the stream) and delete the file.
        // --------------------------------------------------------------------
        listener.stop();
        assertTrue("Unable to delete temporary file after test", tempFile.delete());
    }

    /**
     * Reads a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Writes a value to a private field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the value to set
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
