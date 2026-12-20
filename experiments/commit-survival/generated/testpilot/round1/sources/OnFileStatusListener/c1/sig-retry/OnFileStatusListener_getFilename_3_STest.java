package ch.qos.logback.core.status;

import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_STest {

    @Test
    public void testGetFilename() {
        // Create the listener
        OnFileStatusListener listener = new OnFileStatusListener();

        // By default the filename should be null
        assertNull("Filename should be null before it is set", listener.getFilename());

        // Set a filename using the public API (the API accepts a File, not a String)
        String rawFilename = "test-log-file.log";
        File file = new File(rawFilename);
        listener.setFile(file);

        // The listener stores the absolute path, so compute the expected value
        String expectedFilename = file.getAbsolutePath();

        // Verify that getFilename returns the value we set
        assertEquals(
                "Filename returned by getFilename() does not match the value set via setFile(File)",
                expectedFilename,
                listener.getFilename()
        );
    }
}
