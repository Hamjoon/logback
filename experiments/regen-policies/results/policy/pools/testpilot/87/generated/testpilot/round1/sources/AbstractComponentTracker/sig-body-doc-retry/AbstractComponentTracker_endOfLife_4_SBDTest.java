package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Fixed test for {@link AbstractComponentTracker#endOfLife(String)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The concrete {@code TestTracker} did not implement the abstract
 *       {@code isComponentStale} method.</li>
 *   <li>{@code startLife} is protected in the base class, so it could not be
 *       called directly.</li>
 *   <li>The nested {@code Entry} class is private, therefore the test could
 *       not refer to it directly.</li>
 * </ul>
 *
 * The fixes are:
 * <ol>
 *   <li>Implement {@code isComponentStale} to always return {@code false}.</li>
 *   <li>Expose {@code startLife} (and the internal maps) through public
 *       wrapper methods in the test subclass.</li>
 *   <li>Inspect the private {@code Entry} instance via reflection to obtain
 *       the stored component.</li>
 * </ol>
 */
public class AbstractComponentTracker_endOfLife_4_SBDTest {

    /** Concrete implementation of the abstract tracker for testing purposes. */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        /** Simple implementation – a component is never considered stale. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** Expose the protected {@code startLife} method. */
        public void startLifePublic(String key, Object component) {
            super.startLife(key, component);
        }

        /** Expose the protected {@code liveMap} for assertions. */
        public Map<String, Object> getLiveMap() {
            return this.liveMap;
        }

        /** Expose the protected {@code lingerersMap} for assertions. */
        public Map<String, Object> getLingerersMap() {
            return this.lingerersMap;
        }
    }

    @Test
    public void testEndOfLife() throws Exception {
        TestTracker tracker = new TestTracker();

        // -------------------------------------------------
        // 1. Normal flow – key exists in liveMap
        // -------------------------------------------------
        String key = "myKey";
        Object component = new Object();

        // startLife puts an entry into liveMap
        tracker.startLifePublic(key, component);

        // pre‑condition checks
        assertTrue("liveMap should contain the key before endOfLife",
                tracker.getLiveMap().containsKey(key));
        assertFalse("lingerersMap should be empty before endOfLife",
                tracker.getLingerersMap().containsKey(key));

        // invoke the method under test
        tracker.endOfLife(key);

        // post‑condition checks
        assertFalse("liveMap should no longer contain the key after endOfLife",
                tracker.getLiveMap().containsKey(key));
        assertTrue("lingerersMap should contain the key after endOfLife",
                tracker.getLingerersMap().containsKey(key));

        // The value stored in lingerersMap is a private Entry instance.
        // Use reflection to obtain the component stored inside that Entry.
        Object entry = tracker.getLingerersMap().get(key);
        assertNotNull("Entry in lingerersMap must not be null", entry);

        Field componentField = entry.getClass().getDeclaredField("component");
        componentField.setAccessible(true);
        Object storedComponent = componentField.get(entry);

        assertSame("Component stored in lingerersMap must be the same as the original",
                component, storedComponent);

        // -------------------------------------------------
        // 2. Edge case – key does NOT exist in liveMap
        // -------------------------------------------------
        int liveSizeBefore = tracker.getLiveMap().size();
        int lingerSizeBefore = tracker.getLingerersMap().size();

        tracker.endOfLife("nonExistingKey");

        // Ensure maps are unchanged
        assertEquals("liveMap size must remain unchanged for unknown key",
                liveSizeBefore, tracker.getLiveMap().size());
        assertEquals("lingerersMap size must remain unchanged for unknown key",
                lingerSizeBefore, tracker.getLingerersMap().size());
    }
}
