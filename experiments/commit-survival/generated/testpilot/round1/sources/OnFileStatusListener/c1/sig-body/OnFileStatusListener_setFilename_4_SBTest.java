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
        String expectedFilename = "my-test.log";

        // Act – set a non‑null filename
        listener.setFilename(expectedFilename);

        // Assert – the private field `filename` must contain the value we set
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        assertEquals("Filename should be set to the provided value",
                     expectedFilename, filenameField.get(listener));

        // Act – set a null filename
        listener.setFilename(null);

        // Assert – the field should now be null
        assertNull("Filename should be null after setting null", filenameField.get(listener));
    }
}
