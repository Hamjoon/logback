package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBTest {

    /**
     * Verifies that {@code endOfLife} moves an entry from the live map to the lingerers map
     * and that invoking it with a non‑existent key leaves the internal state unchanged.
     */
    @Test
    public void testEndOfLife() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete tracker (String is used as the component type)
        // --------------------------------------------------------------------
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {
            // No additional behaviour required for the test
        };

        // --------------------------------------------------------------------
        // 2. Obtain references to the protected maps via reflection
        // --------------------------------------------------------------------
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

        // --------------------------------------------------------------------
        // 3. Populate the live map with a known entry
        // --------------------------------------------------------------------
        String key = "testKey";
        AbstractComponentTracker.Entry<String> entry = new AbstractComponentTracker.Entry<>("myComponent");
        liveMap.put(key, entry);

        // --------------------------------------------------------------------
        // 4. Call endOfLife for the existing key
        // --------------------------------------------------------------------
        tracker.endOfLife(key);

        // --------------------------------------------------------------------
        // 5. Verify that the entry has been removed from liveMap and added to lingerersMap
        // --------------------------------------------------------------------
        assertThat("liveMap should no longer contain the key after endOfLife", liveMap.containsKey(key), Matchers.is(false));
        assertThat("lingerersMap should now contain the key after endOfLife", lingerersMap.containsKey(key), Matchers.is(true));
        assertThat("The entry moved to lingerersMap must be the same instance", lingerersMap.get(key), Matchers.sameInstance(entry));

        // --------------------------------------------------------------------
        // 6. Call endOfLife for a non‑existent key and ensure maps stay unchanged
        // --------------------------------------------------------------------
        int liveSizeBefore = liveMap.size();
        int lingerersSizeBefore = lingerersMap.size();

        tracker.endOfLife("nonExistentKey");

        assertThat("liveMap size must remain unchanged when key does not exist", liveMap.size(), Matchers.is(liveSizeBefore));
        assertThat("lingerersMap size must remain unchanged when key does not exist", lingerersMap.size(), Matchers.is(lingerersSizeBefore));
    }
}
