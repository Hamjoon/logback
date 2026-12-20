package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_STest {

    @Test
    public void testGetFilename() {
        // Create the listener
        OnFileStatusListener listener = new OnFileStatusListener();

        // By default the filename should be null
        assertNull("Filename should be null before it is set", listener.getFilename());

        // Set a filename using the public API
        String expectedFilename = "test-log-file.log";
        listener.setFile(expectedFilename);

        // Verify that getFilename returns the value we set
        assertEquals("Filename returned by getFilename() does not match the value set via setFile(String)",
                     expectedFilename, listener.getFilename());
    }
}
