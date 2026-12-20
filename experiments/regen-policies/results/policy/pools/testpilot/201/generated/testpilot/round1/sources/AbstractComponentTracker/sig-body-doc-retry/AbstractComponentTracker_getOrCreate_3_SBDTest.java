package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class AbstractComponentTracker_getOrCreate_3_SBDTest {

    /**
     * Concrete tracker used for the test. It builds a simple String component
     * and records the keys for which {@code buildComponent} was invoked.
     * The component is never considered stale for the purpose of this test.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        final List<String> builtKeys = new ArrayList<>();

        @Override
        protected String buildComponent(String key) {
            builtKeys.add(key);
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String key) {
            // For this test we never treat a component as stale.
            return false;
        }
    }

    @Test
    public void testGetOrCreate() throws Exception {
        TestTracker tracker = new TestTracker();

        // first call – entry does not exist, component must be created
        long ts1 = 1_000L;
        String compA = tracker.getOrCreate("alpha", ts1);
        assertEquals("comp-alpha", compA);
        assertEquals(1, tracker.builtKeys.size());
        assertEquals("alpha", tracker.builtKeys.get(0));

        // verify that the timestamp stored in the internal entry equals ts1
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> liveMap = (Map<String, Object>) liveMapField.get(tracker);
        Object entryA = liveMap.get("alpha");
        assertNotNull(entryA);
        Field tsField = entryA.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long storedTs1 = (Long) tsField.get(entryA);
        assertEquals(ts1, storedTs1);

        // second call with the same key – component must be reused and timestamp updated
        long ts2 = 2_000L;
        String compB = tracker.getOrCreate("alpha", ts2);
        assertSame("Component instance should be reused", compA, compB);
        // buildComponent must not have been called again
        assertEquals(1, tracker.builtKeys.size());

        // verify that the timestamp was updated to ts2
        Object entryB = liveMap.get("alpha");
        long storedTs2 = (Long) tsField.get(entryB);
        assertEquals(ts2, storedTs2);
    }
}
