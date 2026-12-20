package ch.qos.logback.core.status;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() throws Exception {
        // Arrange: create the listener and inject a known filename via reflection
        OnFileStatusListener listener = new OnFileStatusListener();
        String expectedFilename = "test-output.log";

        // The listener does not expose a public setter for the filename, so we set the
        // private field directly. This mirrors the effect of the XML configuration
        // (<file>...</file>) that Logback would normally perform.
        Field filenameField = OnFileStatusListener.class.getDeclaredField("filename");
        filenameField.setAccessible(true);
        filenameField.set(listener, expectedFilename);

        // Act: retrieve the filename via the getter
        String actualFilename = listener.getFilename();

        // Assert: the getter should return the same value that was injected
        assertEquals(
                "The filename returned by getFilename() should match the one set via reflection",
                expectedFilename,
                actualFilename
        );
    }
}
