package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Fixed test for {@link AbstractComponentTracker#getComponentCount()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code AbstractComponentTracker} is abstract and requires an implementation of {@code isComponentStale(Object)}.</li>
 *   <li>The protected maps store {@code Entry<T>} objects, not raw components.</li>
 *   <li>The generic type of the maps was mismatched (String vs. Object).</li>
 * </ul>
 *
 * This version supplies a concrete {@code TestTracker} that implements the missing method,
 * uses the correct {@code Entry} type for the maps, and provides accessor methods so the
 * test can manipulate the maps directly.
 */
public class AbstractComponentTracker_getComponentCount_1_SBTest {

    /**
     * Concrete subclass that:
     * <ul>
     *   <li>implements the abstract {@code isComponentStale} method (always returns {@code false});</li>
     *   <li>exposes the protected {@code liveMap} and {@code lingerersMap} via getters;</li>
     *   <li>provides simple {@code add}/{@code remove} implementations that work with the
     *       map key being the component's {@code toString()} value.</li>
     * </ul>
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        /** All components are considered non‑stale for the purpose of this test. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** Simple {@code add} implementation – puts an {@code Entry} into the live map. */
        @Override
        public void add(Object component) {
            // use the component's {@code toString()} as the map key
            liveMap.put(component.toString(), new Entry<>(component));
        }

        /** Simple {@code remove} implementation – moves the entry from live to lingerers. */
        @Override
        public void remove(Object component) {
            Entry<Object> entry = liveMap.remove(component.toString());
            if (entry != null) {
                lingerersMap.put(component.toString(), entry);
            }
        }

        /** Accessor for the live map (used only by the test). */
        Map<String, Entry<Object>> getLiveMap() {
            return liveMap;
        }

        /** Accessor for the lingerers map (used only by the test). */
        Map<String, Entry<Object>> getLingerersMap() {
            return lingerersMap;
        }
    }

    @Test
    public void testGetComponentCount() {
        TestTracker tracker = new TestTracker();

        // initially both maps are empty
        assertEquals("Count should be 0 when no components are tracked", 0, tracker.getComponentCount());

        // populate the live map directly with Entry objects
        tracker.getLiveMap().put("live1", new TestTracker.Entry<>(new Object()));
        tracker.getLiveMap().put("live2", new TestTracker.Entry<>(new Object()));

        // populate the lingerers map directly with Entry objects
        tracker.getLingerersMap().put("linger1", new TestTracker.Entry<>(new Object()));

        // expected count = 2 (live) + 1 (linger) = 3
        assertEquals("Count should reflect sum of live and lingerers maps", 3, tracker.getComponentCount());

        // remove one entry from the live map
        tracker.getLiveMap().remove("live1");

        // expected count = 1 (live) + 1 (linger) = 2
        assertEquals("Count should update after removal from live map", 2, tracker.getComponentCount());

        // move remaining live entry to lingerers via the remove() method
        tracker.remove("live2");

        // now live map is empty, lingerers map has 2 entries
        assertEquals("Count should reflect only lingerers after moving all live entries", 2, tracker.getComponentCount());

        // clear lingerers map
        tracker.getLingerersMap().clear();

        // final count should be 0 again
        assertEquals("Count should be 0 after clearing all maps", 0, tracker.getComponentCount());
    }
}
