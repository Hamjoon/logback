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
        // Arrange
        OnFileStatusListener listener = new OnFileStatusListener();

        // Act – set a non‑null filename
        String expectedFilename = "test-logback-status.log";
        listener.setFilename(expectedFilename);

        // Assert – the private field must contain the value we set
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        assertEquals("Filename should be stored correctly", expectedFilename, filenameField.get(listener));

        // Act – set a null filename
        listener.setFilename(null);

        // Assert – the private field must now be null
        assertNull("Filename should be null after setting null", filenameField.get(listener));
    }
}
