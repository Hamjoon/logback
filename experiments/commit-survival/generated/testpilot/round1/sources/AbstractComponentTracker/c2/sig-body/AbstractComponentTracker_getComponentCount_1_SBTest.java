package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getComponentCount_1_SBTest {

    /**
     * Concrete subclass that exposes the protected maps of {@link AbstractComponentTracker}
     * so that the test can manipulate them directly.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        @Override
        public void add(Object component) {
            // simple implementation that puts the component into the live map
            liveMap.put(component, component);
        }

        @Override
        public void remove(Object component) {
            // move the component from the live map to the lingerers map
            Object removed = liveMap.remove(component);
            if (removed != null) {
                lingerersMap.put(component, removed);
            }
        }
    }

    @Test
    public void testGetComponentCount() {
        TestTracker tracker = new TestTracker();

        // initially both maps are empty
        assertEquals("Count should be 0 when no components are tracked", 0, tracker.getComponentCount());

        // populate the live map
        tracker.liveMap.put("live1", new Object());
        tracker.liveMap.put("live2", new Object());

        // populate the lingerers map
        tracker.lingerersMap.put("linger1", new Object());

        // expected count = 2 (live) + 1 (linger) = 3
        assertEquals("Count should reflect sum of live and lingerers maps", 3, tracker.getComponentCount());

        // remove one entry from the live map
        tracker.liveMap.remove("live1");

        // expected count = 1 (live) + 1 (linger) = 2
        assertEquals("Count should update after removal from live map", 2, tracker.getComponentCount());

        // move remaining live entry to lingerers via the remove() method
        tracker.remove("live2");

        // now live map is empty, lingerers map has 2 entries
        assertEquals("Count should reflect only lingerers after moving all live entries", 2, tracker.getComponentCount());

        // clear lingerers map
        tracker.lingerersMap.clear();

        // final count should be 0 again
        assertEquals("Count should be 0 after clearing all maps", 0, tracker.getComponentCount());
    }
}
