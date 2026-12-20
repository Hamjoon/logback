package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_endOfLife_4_SBDTest {

    // Concrete implementation of the abstract tracker for testing purposes
    private static class TestTracker extends AbstractComponentTracker<Object> {
        // No additional behaviour required
    }

    @Test
    public void testEndOfLife() {
        TestTracker tracker = new TestTracker();

        // -------------------------------------------------
        // 1. Normal flow – key exists in liveMap
        // -------------------------------------------------
        String key = "myKey";
        Object component = new Object();

        // startLife puts an entry into liveMap
        tracker.startLife(key, component);

        // pre‑condition checks
        assertTrue("liveMap should contain the key before endOfLife", tracker.liveMap.containsKey(key));
        assertFalse("lingerersMap should be empty before endOfLife", tracker.lingerersMap.containsKey(key));

        // invoke the method under test
        tracker.endOfLife(key);

        // post‑condition checks
        assertFalse("liveMap should no longer contain the key after endOfLife", tracker.liveMap.containsKey(key));
        assertTrue("lingerersMap should contain the key after endOfLife", tracker.lingerersMap.containsKey(key));

        AbstractComponentTracker.Entry<Object> lingerEntry = tracker.lingerersMap.get(key);
        assertNotNull("Entry in lingerersMap must not be null", lingerEntry);
        assertSame("Component stored in lingerersMap must be the same as the original", component, lingerEntry.getComponent());

        // -------------------------------------------------
        // 2. Edge case – key does NOT exist in liveMap
        // -------------------------------------------------
        int liveSizeBefore = tracker.liveMap.size();
        int lingerSizeBefore = tracker.lingerersMap.size();

        tracker.endOfLife("nonExistingKey");

        // Ensure maps are unchanged
        assertEquals("liveMap size must remain unchanged for unknown key", liveSizeBefore, tracker.liveMap.size());
        assertEquals("lingerersMap size must remain unchanged for unknown key", lingerSizeBefore, tracker.lingerersMap.size());
    }
}
