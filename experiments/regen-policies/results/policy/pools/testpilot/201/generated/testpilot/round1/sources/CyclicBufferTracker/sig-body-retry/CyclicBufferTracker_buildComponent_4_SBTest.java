package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_SBTest {

    @Test
    public void testBuildComponent() {
        final int bufferSize = 7;

        // Create an anonymous subclass that exposes the protected buildComponent method
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<Integer>() {
            public CyclicBuffer<Integer> exposeBuildComponent(String key) {
                return super.buildComponent(key);
            }
        };

        // Configure the tracker with the desired buffer size (the tracker uses a setter,
        // not a constructor, to define the max size of the buffers it creates)
        tracker.setMaxSize(bufferSize);

        // Invoke the method under test
        CyclicBuffer<Integer> buffer = tracker.exposeBuildComponent("testKey");

        // Verify that a non‑null buffer is returned
        assertNotNull("The buffer should not be null", buffer);

        // Verify that the buffer was created with the expected size
        assertEquals("The buffer should have the configured max size",
                bufferSize, buffer.getMaxSize());

        // Verify that each call creates a new instance (key is not cached)
        CyclicBuffer<Integer> anotherBuffer = tracker.exposeBuildComponent("testKey");
        assertNotSame("Each call should return a distinct buffer instance",
                buffer, anotherBuffer);
    }
}
