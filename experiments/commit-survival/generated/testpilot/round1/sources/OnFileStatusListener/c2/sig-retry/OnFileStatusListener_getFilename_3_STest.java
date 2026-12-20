package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Test class for {@link OnFileStatusListener#getFilename()}.
 */
public class OnFileStatusListener_getFilename_3_STest {

    @Test
    public void testGetFilename() throws Exception {
        // Create a temporary file that will be used as the target for the listener.
        File tempFile = File.createTempFile("logback-status-test", ".log");
        // Ensure the file is removed after the JVM exits.
        tempFile.deleteOnExit();

        // Initialise the listener and associate it with the temporary file.
        OnFileStatusListener listener = new OnFileStatusListener();
        // The listener expects a filename (String), not a File object.
        listener.setFile(tempFile.getAbsolutePath());

        // The filename reported by the listener should be the absolute path of the file.
        String expected = tempFile.getAbsolutePath();
        String actual = listener.getFilename();

        assertEquals(
                "The filename returned by OnFileStatusListener does not match the expected value.",
                expected,
                actual);
    }
}
