package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getComponentCount_1_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that exposes the protected maps for test manipulation.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        void putLive(String key, Object value) {
            liveMap.put(key, value);
        }

        void putLinger(String key, Object value) {
            lingerersMap.put(key, value);
        }
    }

    @Test
    public void testGetComponentCount() {
        TestTracker tracker = new TestTracker();

        // initially empty
        assertEquals("Component count should be 0 for a fresh tracker", 0, tracker.getComponentCount());

        // add one live component
        tracker.putLive("live1", new Object());
        assertEquals("Component count should reflect one live component", 1, tracker.getComponentCount());

        // add a lingerer component
        tracker.putLinger("linger1", new Object());
        assertEquals("Component count should be sum of live and lingerer components", 2, tracker.getComponentCount());

        // add another live component
        tracker.putLive("live2", new Object());
        assertEquals("Component count should now be three", 3, tracker.getComponentCount());
    }
}
