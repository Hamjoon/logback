package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class OnFileStatusListener_setFilename_4_SBTest {

    @Test
    public void testSetFilename() throws Exception {
        // Arrange
        OnFileStatusListener listener = new OnFileStatusListener();

        // Access the private 'filename' field via reflection
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);

        // Pre‑condition: the field should be null before any call
        assertNull("filename should be null before setFilename()", filenameField.get(listener));

        // Act – set a non‑null filename
        String firstName = "log-output.txt";
        listener.setFilename(firstName);

        // Assert – the private field now holds the supplied value
        assertEquals("filename should be updated to the supplied value", firstName,
                filenameField.get(listener));

        // Act – set the filename to null
        listener.setFilename(null);

        // Assert – the field should now be null again
        assertNull("filename should be null after setting null", filenameField.get(listener));
    }
}
