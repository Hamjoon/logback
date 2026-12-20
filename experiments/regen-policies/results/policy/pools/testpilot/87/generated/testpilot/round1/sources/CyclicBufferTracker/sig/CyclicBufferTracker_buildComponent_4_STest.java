package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_STest {

    @Test
    public void testBuildComponent() throws Exception {
        // instantiate a tracker for Object events
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // first buffer creation
        CyclicBuffer<Object> buffer1 = tracker.buildComponent("myKey");
        assertNotNull("First buffer should not be null", buffer1);

        // second buffer creation with the same key – should be a new instance
        CyclicBuffer<Object> buffer2 = tracker.buildComponent("myKey");
        assertNotNull("Second buffer should not be null", buffer2);
        assertNotSame("Two calls to buildComponent must return distinct buffers", buffer1, buffer2);

        // obtain the internal maxSize field of CyclicBuffer via reflection
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int maxSize1 = (int) maxSizeField.get(buffer1);
        int maxSize2 = (int) maxSizeField.get(buffer2);

        // the expected size is the tracker's configured maxSize (default is 256)
        int expectedSize;
        try {
            // try to use a public getter if it exists
            expectedSize = (int) tracker.getClass()
                    .getMethod("getMaxSize")
                    .invoke(tracker);
        } catch (NoSuchMethodException e) {
            // fallback to the known default used by Logback
            expectedSize = 256;
        }

        assertEquals("Buffer 1 should have the tracker's maxSize", expectedSize, maxSize1);
        assertEquals("Buffer 2 should have the tracker's maxSize", expectedSize, maxSize2);
    }
}
