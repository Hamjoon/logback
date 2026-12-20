package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getComponentCount_1_SBTest {

    @Test
    public void testGetComponentCount() {
        // Create a concrete instance of the abstract tracker.
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {
            @Override
            protected String getComponentName(String component) {
                // In this simple test the component itself is its name.
                return component;
            }

            @Override
            protected boolean isComponentStale(String component) {
                // For this test we never consider a component stale.
                return false;
            }
        };

        // Populate the protected liveMap and lingerersMap directly using Entry objects.
        long now = System.currentTimeMillis();
        tracker.liveMap.put("live1", new AbstractComponentTracker.Entry<>("component1", now));
        tracker.liveMap.put("live2", new AbstractComponentTracker.Entry<>("component2", now));
        tracker.lingerersMap.put("linger1", new AbstractComponentTracker.Entry<>("component3", now));

        // Verify that the count equals the sum of both maps' sizes.
        assertEquals(3, tracker.getComponentCount());

        // Clear the maps and verify that the count is zero.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
        assertEquals(0, tracker.getComponentCount());
    }
}
