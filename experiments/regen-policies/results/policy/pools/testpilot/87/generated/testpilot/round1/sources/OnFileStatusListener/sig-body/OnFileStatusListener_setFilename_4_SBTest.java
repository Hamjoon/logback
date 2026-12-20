package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnFileStatusListener#setFilename(String)}.
 */
public class OnFileStatusListener_setFilename_4_SBTest {

    @Test
    public void testSetFilename() throws Exception {
        // Arrange: create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // Act: set a filename
        String firstName = "first.log";
        listener.setFilename(firstName);

        // Assert: the private field "filename" now holds the value we set
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        assertEquals("Filename should be set to first.log", firstName, filenameField.get(listener));

        // Act: change the filename again
        String secondName = "second.log";
        listener.setFilename(secondName);

        // Assert: the field reflects the new value
        assertEquals("Filename should be updated to second.log", secondName, filenameField.get(listener));
    }
}
