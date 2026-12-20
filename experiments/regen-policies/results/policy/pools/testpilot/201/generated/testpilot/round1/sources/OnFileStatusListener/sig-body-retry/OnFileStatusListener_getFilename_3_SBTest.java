package ch.qos.logback.core.status;

import org.junit.Test;
import java.io.File;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() {
        // Arrange: create the listener and set a file (the API expects a java.io.File)
        OnFileStatusListener listener = new OnFileStatusListener();
        String expectedPath = "test-output.log";
        File file = new File(expectedPath);
        listener.setFile(file);                     // <-- corrected method call

        // Act: retrieve the filename via the getter
        String actualFilename = listener.getFilename();

        // Assert: the getter should return the absolute path of the file that was set
        assertEquals("The filename returned by getFilename() should match the absolute path of the file set via setFile(File).",
                     file.getAbsolutePath(), actualFilename);
    }
}
