package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() {
        // Arrange: create the listener and set a filename
        OnFileStatusListener listener = new OnFileStatusListener();
        String expectedFilename = "test-status.log";

        // The OnFileStatusListener exposes a setter for the file name.
        // If the API changes, reflection could be used, but the current
        // public API provides setFile(String).
        listener.setFile(expectedFilename);

        // Act: retrieve the filename via the getter under test
        String actualFilename = listener.getFilename();

        // Assert: the getter must return the same value that was set
        assertEquals("The filename returned by getFilename() should match the value set via setFile()", 
                     expectedFilename, actualFilename);
    }
}
