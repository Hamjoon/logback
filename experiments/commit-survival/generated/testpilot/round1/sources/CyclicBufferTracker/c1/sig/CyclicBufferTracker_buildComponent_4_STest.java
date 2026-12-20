package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_STest {

    @Test
    public void testBuildComponent() throws Exception {
        // Create a concrete instance of the abstract CyclicBufferTracker with a known maxSize
        final int expectedMaxSize = 7;
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<String>(expectedMaxSize) {
            // No additional behaviour needed for this test
        };

        // Access the protected buildComponent method via reflection
        Method buildComponentMethod = CyclicBufferTracker.class
                .getDeclaredMethod("buildComponent", String.class);
        buildComponentMethod.setAccessible(true);

        // Invoke the method
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> buffer = (CyclicBuffer<String>) buildComponentMethod.invoke(tracker, "testKey");

        // Verify that a CyclicBuffer was created
        assertNotNull("The returned buffer should not be null", buffer);
        // Verify that the buffer has the expected max size (as supplied to the tracker)
        assertEquals("The buffer's max size should match the tracker's configuration",
                expectedMaxSize, buffer.getMaxSize());
        // Verify that the newly created buffer is initially empty
        assertEquals("A newly built buffer should contain no elements", 0, buffer.length());
    }
}
