package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBDTest {

    /**
     * Verifies that {@code endOfLife} moves an entry from {@code liveMap}
     * to {@code lingerersMap} when the key exists, and leaves the maps
     * untouched when the key does not exist.
     */
    @Test
    public void testEndOfLife() {
        // -----------------------------------------------------------------
        // Arrange – create a concrete tracker and populate its liveMap
        // -----------------------------------------------------------------
        TestTracker tracker = new TestTracker();

        // a mock entry – the concrete type is not important for this test
        Object mockEntry = Mockito.mock(Object.class);

        // put the entry under a known key (use raw map to avoid referencing the private Entry type)
        @SuppressWarnings({ "unchecked", "rawtypes" })
        Map liveMapRaw = (Map) tracker.liveMap;
        liveMapRaw.put("existing", mockEntry);

        // keep a snapshot of the maps before the call (raw maps are fine for size checks)
        int liveMapSizeBefore = tracker.liveMap.size();
        int lingerersMapSizeBefore = tracker.lingerersMap.size();

        // -----------------------------------------------------------------
        // Act – call endOfLife for an existing key
        // -----------------------------------------------------------------
        tracker.endOfLife("existing");

        // -----------------------------------------------------------------
        // Assert – the entry has been removed from liveMap and added to lingerersMap
        // -----------------------------------------------------------------
        assertThat("liveMap should no longer contain the key after endOfLife",
                tracker.liveMap.containsKey("existing"), Matchers.is(false));

        assertThat("lingerersMap should now contain the key after endOfLife",
                tracker.lingerersMap.containsKey("existing"), Matchers.is(true));

        assertThat("The entry stored in lingerersMap must be the same instance that was in liveMap",
                tracker.lingerersMap.get("existing"), Matchers.sameInstance(mockEntry));

        // -----------------------------------------------------------------
        // Act – call endOfLife for a non‑existing key
        // -----------------------------------------------------------------
        tracker.endOfLife("missing");

        // -----------------------------------------------------------------
        // Assert – maps stay unchanged (no new entries, no removal)
        // -----------------------------------------------------------------
        assertThat("liveMap size must stay unchanged after calling endOfLife with a missing key",
                tracker.liveMap.size(), Matchers.is(liveMapSizeBefore));

        assertThat("lingerersMap size must stay unchanged after calling endOfLife with a missing key",
                tracker.lingerersMap.size(), Matchers.is(lingerersMapSizeBefore));
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * exposing the protected maps for test purposes.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        // No additional behaviour required – the superclass implementation
        // of endOfLife is what we are testing.

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }
    }
}
