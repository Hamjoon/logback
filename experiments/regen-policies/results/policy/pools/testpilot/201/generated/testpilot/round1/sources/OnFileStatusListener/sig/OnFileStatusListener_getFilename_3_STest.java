package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link OnFileStatusListener#getFilename()}.
 */
public class OnFileStatusListener_getFilename_3_STest {

    @Test
    public void testGetFilename() throws IOException {
        // Arrange: create a temporary file and configure the listener with it
        File tempFile = File.createTempFile("OnFileStatusListenerTest", ".log");
        tempFile.deleteOnExit();

        OnFileStatusListener listener = new OnFileStatusListener();
        // The public API provides a setter for the file; this is the usual way to configure it.
        listener.setFile(tempFile);

        // Act: retrieve the filename reported by the listener
        String actualFilename = listener.getFilename();

        // Assert: the returned filename must match the absolute path of the file we set
        assertNotNull("Filename should not be null after setting a file", actualFilename);
        assertEquals("Filename returned by getFilename() does not match the file set via setFile()",
                tempFile.getAbsolutePath(), actualFilename);
    }
}
