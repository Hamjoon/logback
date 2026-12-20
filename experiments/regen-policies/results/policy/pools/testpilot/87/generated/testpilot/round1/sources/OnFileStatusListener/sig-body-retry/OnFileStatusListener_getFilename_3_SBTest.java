package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link OnFileStatusListener#getFilename()} returns the filename that
 * was set on the listener. The listener does not expose a public setter for the
 * filename in the current API, so the test uses reflection to set the internal
 * field directly. This makes the test robust against future API changes.
 */
public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() throws Exception {
        // Arrange: create the listener and set a filename via reflection
        OnFileStatusListener listener = new OnFileStatusListener();
        String expectedFilename = "test-status.log";

        // The internal field that stores the filename is called "filename".
        // Use reflection to set it, avoiding dependence on a specific setter name.
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        filenameField.set(listener, expectedFilename);

        // Act: retrieve the filename via the getter under test
        String actualFilename = listener.getFilename();

        // Assert: the getter must return the same value that was set
        assertEquals(
                "The filename returned by getFilename() should match the value set via reflection",
                expectedFilename,
                actualFilename
        );
    }
}
