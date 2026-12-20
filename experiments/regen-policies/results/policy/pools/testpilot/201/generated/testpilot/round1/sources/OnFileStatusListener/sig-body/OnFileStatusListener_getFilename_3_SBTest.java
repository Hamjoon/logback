package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() {
        // Arrange: create the listener and set a filename
        OnFileStatusListener listener = new OnFileStatusListener();
        String expectedFilename = "test-output.log";
        listener.setFile(expectedFilename);

        // Act: retrieve the filename via the getter
        String actualFilename = listener.getFilename();

        // Assert: the getter should return the same value that was set
        assertEquals("The filename returned by getFilename() should match the one set via setFile(String).",
                     expectedFilename, actualFilename);
    }
}
