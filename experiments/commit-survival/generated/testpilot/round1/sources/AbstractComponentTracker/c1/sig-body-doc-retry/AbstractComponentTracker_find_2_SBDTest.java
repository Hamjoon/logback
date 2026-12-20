package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBDTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that never treats a component as stale.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        @Override
        protected boolean isComponentStale(String component) {
            // In this test we never consider a component stale.
            return false;
        }
    }

    @Test
    public void testFind() {
        TestTracker tracker = new TestTracker();

        // add a component and verify that find returns it
        tracker.add("myKey", "myComponent");
        assertEquals("myComponent", tracker.find("myKey"));

        // a key that has never been added should return null
        assertNull(tracker.find("unknownKey"));

        // after removal the key should also return null
        tracker.remove("myKey");
        assertNull(tracker.find("myKey"));
    }
}
