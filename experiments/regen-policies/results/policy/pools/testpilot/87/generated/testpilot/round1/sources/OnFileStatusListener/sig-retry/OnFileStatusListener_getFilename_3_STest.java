package ch.qos.logback.core.status;

import org.junit.Test;
import java.io.File;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_STest {

    @Test
    public void testGetFilename() {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // Initially the filename should be null
        assertNull("Filename should be null before it is set", listener.getFilename());

        // Define a test filename and set it on the listener using a File object
        File testFile = new File("test-log-file.log");
        listener.setFile(testFile);

        // Verify that getFilename returns the absolute path of the file that was set
        String expectedFilename = testFile.getAbsolutePath();
        assertEquals("getFilename should return the filename that was set via setFile",
                     expectedFilename, listener.getFilename());
    }
}
