package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code buildComponent}
     * method for testing purposes.
     */
    private static class TestTracker extends CyclicBufferTracker<String> {
        TestTracker(int bufferSize) {
            super(bufferSize);
        }

        CyclicBuffer<String> exposeBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @Test
    public void testBuildComponent() {
        // Arrange: create a tracker with a known buffer size
        final int expectedSize = 12;
        TestTracker tracker = new TestTracker(expectedSize);

        // Act: invoke the protected method via the exposing subclass
        CyclicBuffer<String> buffer = tracker.exposeBuildComponent("someKey");

        // Assert: the buffer is created and configured correctly
        assertNotNull("The returned CyclicBuffer should not be null", buffer);
        assertEquals("The buffer's max size should match the tracker configuration",
                expectedSize, buffer.getMaxSize());
        // The newly created buffer should be empty
        assertEquals("A newly built buffer should contain no elements", 0, buffer.length());
    }
}
