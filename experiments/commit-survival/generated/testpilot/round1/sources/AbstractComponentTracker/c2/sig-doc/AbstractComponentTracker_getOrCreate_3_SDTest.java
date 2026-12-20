package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SDTest {

    @Test
    public void testGetOrCreate() {
        // Create a concrete tracker that produces a new Object for each key
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            @Override
            protected Object createComponent(String key) {
                return new Object();
            }
        };
        // Use a very short expiration to make the test deterministic
        tracker.setComponentExpirationMs(100L);

        long baseTime = 1_000L; // arbitrary start timestamp

        // First creation for two distinct keys
        Object compK1First = tracker.getOrCreate("k1", baseTime);
        Object compK2First = tracker.getOrCreate("k2", baseTime);
        assertNotNull(compK1First);
        assertNotNull(compK2First);
        assertNotSame("Different keys must yield different components", compK1First, compK2First);

        // Within expiration window: same key should return the same component
        Object compK1Again = tracker.getOrCreate("k1", baseTime + 50L);
        assertSame("Component should be reused within expiration", compK1First, compK1Again);

        // Beyond expiration: a new component must be created for the same key
        Object compK1New = tracker.getOrCreate("k1", baseTime + 200L);
        assertNotSame("Component must be recreated after expiration", compK1First, compK1New);

        // The second key should also have been purged as stale; a new component is expected
        Object compK2New = tracker.getOrCreate("k2", baseTime + 200L);
        assertNotSame("Stale component should be removed and recreated", compK2First, compK2New);
    }
}
