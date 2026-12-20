package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_STest {

    @Test
    public void testGetFilename() {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // Initially the filename should be null
        assertNull("Filename should be null before it is set", listener.getFilename());

        // Define a test filename and set it on the listener
        String expectedFilename = "test-log-file.log";
        listener.setFile(expectedFilename);

        // Verify that getFilename returns the value that was set
        assertEquals("getFilename should return the filename that was set via setFile",
                     expectedFilename, listener.getFilename());
    }
}
