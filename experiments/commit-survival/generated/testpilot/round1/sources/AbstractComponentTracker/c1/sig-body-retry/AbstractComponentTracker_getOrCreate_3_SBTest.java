package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 * The test verifies that a component is created on first request,
 * that the same component instance is returned on subsequent calls for the same key,
 * and that the timestamp stored in the internal entry is updated.
 */
public class AbstractComponentTracker_getOrCreate_3_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that creates a String component based on the supplied key.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        @Override
        protected String buildComponent(String key) {
            // each call creates a new String instance; the tracker must reuse it
            return new String(key + "-component");
        }

        @Override
        protected void cleanUp(String component) {
            // no‑op for this test
        }

        @Override
        protected boolean isComponentStale(String component) {
            // For this test we never consider a component stale
            return false;
        }
    }

    @Test
    public void testGetOrCreate() throws Exception {
        StringTracker tracker = new StringTracker();

        // first call – component must be created and timestamp set to 100L
        String comp1 = tracker.getOrCreate("alpha", 100L);
        assertNotNull(comp1);
        assertEquals("alpha-component", comp1);

        // obtain the internal liveMap via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> liveMap = (Map<String, ?>) liveMapField.get(tracker);
        assertTrue("liveMap should contain the key after first getOrCreate", liveMap.containsKey("alpha"));

        // retrieve the Entry object and verify its timestamp
        Object entry = liveMap.get("alpha");
        Field timestampField = entry.getClass().getDeclaredField("timestamp");
        timestampField.setAccessible(true);
        long ts1 = (Long) timestampField.get(entry);
        assertEquals(100L, ts1);

        // second call – should return the same component instance and update timestamp to 200L
        String comp2 = tracker.getOrCreate("alpha", 200L);
        assertSame("Subsequent getOrCreate must return the same component instance", comp1, comp2);

        // verify that the timestamp inside the same entry has been updated
        long ts2 = (Long) timestampField.get(entry);
        assertEquals(200L, ts2);
    }
}
