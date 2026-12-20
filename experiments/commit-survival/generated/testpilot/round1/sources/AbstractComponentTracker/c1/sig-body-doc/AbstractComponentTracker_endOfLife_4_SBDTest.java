package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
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

        // a mock Entry – the concrete type is not important for this test
        @SuppressWarnings("unchecked")
        AbstractComponentTracker.Entry<Object> mockEntry =
                (AbstractComponentTracker.Entry<Object>) Mockito.mock(AbstractComponentTracker.Entry.class);

        // put the entry under a known key
        String existingKey = "existing";
        tracker.liveMap.put(existingKey, mockEntry);

        // keep a snapshot of the maps before the call
        Map<String, AbstractComponentTracker.Entry<Object>> liveMapBefore = tracker.liveMap;
        Map<String, AbstractComponentTracker.Entry<Object>> lingerersMapBefore = tracker.lingerersMap;

        // -----------------------------------------------------------------
        // Act – call endOfLife for an existing key
        // -----------------------------------------------------------------
        tracker.endOfLife(existingKey);

        // -----------------------------------------------------------------
        // Assert – the entry has been removed from liveMap and added to lingerersMap
        // -----------------------------------------------------------------
        assertThat("liveMap should no longer contain the key after endOfLife",
                tracker.liveMap.containsKey(existingKey), Matchers.is(false));

        assertThat("lingerersMap should now contain the key after endOfLife",
                tracker.lingerersMap.containsKey(existingKey), Matchers.is(true));

        assertThat("The entry stored in lingerersMap must be the same instance that was in liveMap",
                tracker.lingerersMap.get(existingKey), Matchers.sameInstance(mockEntry));

        // -----------------------------------------------------------------
        // Act – call endOfLife for a non‑existing key
        // -----------------------------------------------------------------
        String missingKey = "missing";
        tracker.endOfLife(missingKey);

        // -----------------------------------------------------------------
        // Assert – maps stay unchanged (no new entries, no removal)
        // -----------------------------------------------------------------
        assertThat("liveMap size must stay unchanged after calling endOfLife with a missing key",
                tracker.liveMap.size(), Matchers.is(liveMapBefore.size()));

        assertThat("lingerersMap size must stay unchanged after calling endOfLife with a missing key",
                tracker.lingerersMap.size(), Matchers.is(lingerersMapBefore.size()));
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * exposing the protected maps for test purposes.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        // No additional behaviour required – the superclass implementation
        // of endOfLife is what we are testing.
    }
}
