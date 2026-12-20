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
 *
 * The original test tried to instantiate the private {@code Entry} class directly
 * and created an anonymous subclass without implementing the required abstract
 * method {@code isComponentStale(String)}.  Both issues prevented the test from
 * compiling.
 *
 * This fixed version:
 * <ul>
 *   <li>Provides a concrete implementation of {@code isComponentStale(String)}.</li>
 *   <li>Uses the public {@code startOfLife(String, T)} method to populate the
 *       live map instead of constructing {@code Entry} directly.</li>
 *   <li>Accesses the internal maps via reflection using raw {@code Map} types,
 *       avoiding the need to reference the private {@code Entry} class.</li>
 *   <li>Verifies that {@code endOfLife} moves the key from the live map to the
 *       lingerers map and that a non‑existent key leaves the maps unchanged.</li>
 * </ul>
 */
public class AbstractComponentTracker_endOfLife_4_SBTest {

    /**
     * Verifies that {@code endOfLife} moves an entry from the live map to the
     * lingerers map and that invoking it with a non‑existent key leaves the
     * internal state unchanged.
     */
    @Test
    public void testEndOfLife() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete tracker (String is used as the component type)
        // --------------------------------------------------------------------
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {
            @Override
            protected boolean isComponentStale(String key) {
                // For this test we never consider a component stale.
                return false;
            }
        };

        // --------------------------------------------------------------------
        // 2. Obtain references to the internal maps via reflection.
        //    The maps are declared as private fields of type
        //    Map<String, AbstractComponentTracker.Entry<T>>.
        //    We use raw Map types because Entry is a private inner class.
        // --------------------------------------------------------------------
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> liveMap = (Map<String, Object>) liveMapField.get(tracker);

        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> lingerersMap = (Map<String, Object>) lingerersMapField.get(tracker);

        // --------------------------------------------------------------------
        // 3. Populate the live map using the public API.
        // --------------------------------------------------------------------
        String key = "testKey";
        String component = "myComponent";
        tracker.startOfLife(key, component);

        // sanity check that the entry is indeed in the live map before we call endOfLife
        assertThat("liveMap should contain the key after startOfLife", liveMap.containsKey(key), Matchers.is(true));
        assertThat("lingerersMap should not contain the key after startOfLife", lingerersMap.containsKey(key), Matchers.is(false));

        // --------------------------------------------------------------------
        // 4. Call endOfLife for the existing key.
        // --------------------------------------------------------------------
        tracker.endOfLife(key);

        // --------------------------------------------------------------------
        // 5. Verify that the entry has been removed from liveMap and added to lingerersMap.
        // --------------------------------------------------------------------
        assertThat("liveMap should no longer contain the key after endOfLife", liveMap.containsKey(key), Matchers.is(false));
        assertThat("lingerersMap should now contain the key after endOfLife", lingerersMap.containsKey(key), Matchers.is(true));

        // --------------------------------------------------------------------
        // 6. Call endOfLife for a non‑existent key and ensure maps stay unchanged.
        // --------------------------------------------------------------------
        int liveSizeBefore = liveMap.size();
        int lingerersSizeBefore = lingerersMap.size();

        tracker.endOfLife("nonExistentKey");

        assertThat("liveMap size must remain unchanged when key does not exist", liveMap.size(), Matchers.is(liveSizeBefore));
        assertThat("lingerersMap size must remain unchanged when key does not exist", lingerersMap.size(), Matchers.is(lingerersSizeBefore));
    }
}
