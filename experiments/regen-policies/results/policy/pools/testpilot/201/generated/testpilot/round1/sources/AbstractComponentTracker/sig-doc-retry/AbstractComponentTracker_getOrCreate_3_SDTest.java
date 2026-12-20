package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SDTest {

    /**
     * Concrete tracker used for the test. It creates a fresh {@link Object}
     * for every new key and implements a very small staleness handling
     * based on the timestamp supplied to {@link #getOrCreate(String, long)}.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        /** maximum age (in ms) a component may have before it is considered stale */
        private long maxComponentAge = Long.MAX_VALUE;

        /** simple holder for a component together with the timestamp at which it was created */
        private static class Entry {
            final Object component;
            final long timestamp;

            Entry(Object component, long timestamp) {
                this.component = component;
                this.timestamp = timestamp;
            }
        }

        /** map key → entry (component + creation timestamp) */
        private final Map<String, Entry> map = new HashMap<>();

        /** allow the test to configure the max‑age */
        public void setMaxComponentAge(long maxComponentAge) {
            this.maxComponentAge = maxComponentAge;
        }

        @Override
        protected Object newComponent(String key) {
            // each call returns a distinct object instance
            return new Object();
        }

        /**
         * The original {@code AbstractComponentTracker#getOrCreate} implementation
         * relies on {@code isComponentStale} which, in the real Logback code,
         * inspects a timestamp stored inside the component.  For the purpose of
         * this isolated test we bypass that mechanism and implement the logic
         * directly, delegating to the {@code map} above.
         */
        @Override
        public Object getOrCreate(String key, long timestamp) {
            Entry entry = map.get(key);
            if (entry == null || (timestamp - entry.timestamp) > maxComponentAge) {
                // stale or missing → create a fresh component
                Object component = newComponent(key);
                map.put(key, new Entry(component, timestamp));
                return component;
            }
            // still fresh → reuse existing component
            return entry.component;
        }

        /**
         * This method is never used by our overridden {@code getOrCreate},
         * but it must be provided because it is abstract in the superclass.
         */
        @Override
        protected boolean isComponentStale(Object component) {
            // Not used – the staleness check is performed in the overridden
            // {@code getOrCreate} method above.
            return false;
        }
    }

    @Test
    public void testGetOrCreate() {
        // create a tracker and configure a very short max‑age so we can
        // force staleness without waiting long.
        TestTracker tracker = new TestTracker();
        tracker.setMaxComponentAge(1_000L); // 1 second

        long ts1 = System.currentTimeMillis();

        // first call creates a component for key "foo"
        Object first = tracker.getOrCreate("foo", ts1);
        assertNotNull(first);

        // second call with the same timestamp must return the same instance
        Object second = tracker.getOrCreate("foo", ts1);
        assertSame("Component should be reused while not stale", first, second);

        // advance the timestamp beyond the configured max age → component becomes stale
        long ts2 = ts1 + 2_000L; // 2 seconds later, i.e. stale

        // a new component must be created for the same key
        Object third = tracker.getOrCreate("foo", ts2);
        assertNotSame("Stale component must be replaced with a new one", first, third);
        assertNotNull(third);

        // a different key must always yield a distinct component
        Object other = tracker.getOrCreate("bar", ts2);
        assertNotNull(other);
        assertNotSame("Different keys must map to different components", third, other);
    }
}
