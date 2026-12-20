package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that exposes the internal maps for verification.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        Map<String, Entry<Object>> live() {
            return liveMap;
        }

        Map<String, Entry<Object>> lingerers() {
            return lingerersMap;
        }
    }

    @Test
    public void testEndOfLife() {
        TestTracker tracker = new TestTracker();

        // --- scenario 1: key is present in liveMap -------------------------
        String key = "presentKey";
        Object component = new Object();
        AbstractComponentTracker.Entry<Object> entry = new AbstractComponentTracker.Entry<>(component);

        // put the entry into the live map manually
        tracker.live().put(key, entry);

        // pre‑conditions
        assertTrue("liveMap should contain the key before endOfLife", tracker.live().containsKey(key));
        assertFalse("lingerersMap should not contain the key before endOfLife", tracker.lingerers().containsKey(key));

        // invoke the method under test
        tracker.endOfLife(key);

        // post‑conditions
        assertFalse("liveMap should no longer contain the key after endOfLife", tracker.live().containsKey(key));
        assertTrue("lingerersMap should contain the key after endOfLife", tracker.lingerers().containsKey(key));
        assertSame("The same Entry instance must be moved to lingerersMap", entry, tracker.lingerers().get(key));

        // --- scenario 2: key is absent ------------------------------------
        int liveSizeBefore = tracker.live().size();
        int lingerSizeBefore = tracker.lingerers().size();

        tracker.endOfLife("absentKey");

        // maps must remain unchanged
        assertEquals("liveMap size must stay unchanged when key is absent", liveSizeBefore, tracker.live().size());
        assertEquals("lingerersMap size must stay unchanged when key is absent", lingerSizeBefore, tracker.lingerers().size());
    }
}
