package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_buildComponent_4_STest {

    @Test
    public void testBuildComponent() {
        // Subclass the tracker to expose the protected buildComponent method
        class TestTracker extends CyclicBufferTracker<String> {
            CyclicBuffer<String> exposeBuildComponent(String key) {
                return super.buildComponent(key);
            }
        }

        TestTracker tracker = new TestTracker();

        // Use a non‑default size to verify that the size is honoured
        int expectedSize = 7;
        tracker.setMaxSize(expectedSize);

        CyclicBuffer<String> buffer = tracker.exposeBuildComponent("someKey");

        // Verify that a buffer is created and its configuration matches the tracker settings
        assertNotNull("The returned CyclicBuffer should not be null", buffer);
        assertEquals("CyclicBuffer should be created with the tracker's maxSize",
                expectedSize, buffer.getMaxSize());
        assertEquals("Newly created CyclicBuffer should be empty", 0, buffer.size());
    }
}
