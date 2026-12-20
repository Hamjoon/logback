package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link OnFileStatusListener#setFilename(String)}.
 */
public class OnFileStatusListener_setFilename_4_STest {

    @Test
    public void testSetFilename() throws Exception {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // Access the private 'filename' field via reflection
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);

        // Verify the initial state (should be null)
        assertNull("Filename should be null before calling setFilename()", filenameField.get(listener));

        // Set a new filename
        String testFilename = "test-output.log";
        listener.setFilename(testFilename);

        // Verify that the private field now holds the new value
        assertEquals("Filename should be updated by setFilename()", testFilename, filenameField.get(listener));
    }
}
