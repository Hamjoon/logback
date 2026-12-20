package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SDTest {

    /**
     * Concrete tracker used for the test. It creates a fresh {@link Object}
     * for every new key.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        @Override
        protected Object newComponent(String key) {
            // each call returns a distinct object instance
            return new Object();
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
