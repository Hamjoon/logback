package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_STest {

    @Test
    public void testBuildComponent() throws Exception {
        // The tracker has a no‑arg constructor; we set the desired max size via the public setter.
        final int expectedMaxSize = 7;
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<String>() {
            // No extra behaviour required for this test.
        };
        // configure the tracker to use the expected max size
        tracker.setMaxSize(expectedMaxSize);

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
