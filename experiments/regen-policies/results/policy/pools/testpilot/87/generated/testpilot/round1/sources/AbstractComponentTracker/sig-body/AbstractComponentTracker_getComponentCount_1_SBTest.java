package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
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
        };

        // Populate the protected liveMap and lingerersMap directly.
        tracker.liveMap.put("live1", "component1");
        tracker.liveMap.put("live2", "component2");
        tracker.lingerersMap.put("linger1", "component3");

        // Verify that the count equals the sum of both maps' sizes.
        assertEquals(3, tracker.getComponentCount());

        // Clear the maps and verify that the count is zero.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
        assertEquals(0, tracker.getComponentCount());
    }
}
