package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SDTest {

    @Test
    public void testGetOrCreate() {
        // Create a concrete tracker that produces a new Object for each key.
        // The tracker is configured with a very short expiration (100 ms) and
        // never treats a component as stale.
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            {
                // The field is protected in the Logback implementation, so we can set it here.
                this.componentExpirationMs = 100L;
            }

            @Override
            protected Object createComponent(String key) {
                return new Object();
            }

            @Override
            protected boolean isComponentStale(Object component) {
                // No additional staleness logic – rely solely on the expiration time.
                return false;
            }
        };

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
