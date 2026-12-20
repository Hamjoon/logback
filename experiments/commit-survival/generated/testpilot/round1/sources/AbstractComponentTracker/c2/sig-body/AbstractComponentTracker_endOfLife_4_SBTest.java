package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When a key is present in the live map, {@code endOfLife} removes it from the live map
 *       and puts the same entry into the lingerers map.</li>
 *   <li>When a key is not present, {@code endOfLife} leaves both maps unchanged and does not
 *       throw an exception.</li>
 * </ul>
 */
public class AbstractComponentTracker_endOfLife_4_SBTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that simply
     * forwards the protected {@code startOfLife} method so we can populate the
     * live map in the test.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        // expose the protected startOfLife method for the test
        @Override
        public void startOfLife(String key, String component) {
            super.startOfLife(key, component);
        }
    }

    @Test
    public void testEndOfLife() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a tracker and put a component into the live map
        // --------------------------------------------------------------------
        TestTracker tracker = new TestTracker();
        String key = "myKey";
        String component = "myComponent";

        // populate the live map via the public startOfLife method
        tracker.startOfLife(key, component);

        // obtain references to the internal maps via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.Entry<String>> liveMap =
                (Map<String, AbstractComponentTracker.Entry<String>>) liveMapField.get(tracker);

        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.Entry<String>> lingerersMap =
                (Map<String, AbstractComponentTracker.Entry<String>>) lingerersMapField.get(tracker);

        // sanity check – the key must be present in the live map before endOfLife
        assertTrue("liveMap should contain the key before endOfLife", liveMap.containsKey(key));
        assertFalse("lingerersMap should not contain the key before endOfLife", lingerersMap.containsKey(key));

        // --------------------------------------------------------------------
        // Act – invoke endOfLife for the existing key
        // --------------------------------------------------------------------
        tracker.endOfLife(key);

        // --------------------------------------------------------------------
        // Assert – the key has moved from liveMap to lingerersMap
        // --------------------------------------------------------------------
        assertFalse("liveMap should no longer contain the key after endOfLife", liveMap.containsKey(key));
        assertTrue("lingerersMap should contain the key after endOfLife", lingerersMap.containsKey(key));

        // the entry stored in lingerersMap must be the same as the one that was in liveMap
        AbstractComponentTracker.Entry<String> lingerEntry = lingerersMap.get(key);
        assertNotNull("Entry in lingerersMap must not be null", lingerEntry);
        assertEquals("Component stored in lingerersMap must be the original component",
                component, lingerEntry.getComponent());

        // --------------------------------------------------------------------
        // Act – invoke endOfLife for a non‑existent key and verify no side effects
        // --------------------------------------------------------------------
        int liveSizeBefore = liveMap.size();
        int lingerSizeBefore = lingerersMap.size();

        tracker.endOfLife("nonExistentKey");

        assertEquals("liveMap size must stay unchanged when ending life of unknown key",
                liveSizeBefore, liveMap.size());
        assertEquals("lingerersMap size must stay unchanged when ending life of unknown key",
                lingerSizeBefore, lingerersMap.size());
    }
}
