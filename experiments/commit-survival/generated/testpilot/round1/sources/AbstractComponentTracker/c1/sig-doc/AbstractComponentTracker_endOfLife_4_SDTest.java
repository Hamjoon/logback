package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_endOfLife_4_SDTest {

    @Test
    public void testEndOfLife() {
        // Create a concrete instance of the abstract class
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            protected String getComponentName(Object component) {
                // Simple implementation sufficient for the test
                return component == null ? null : component.toString();
            }
        };

        String key = "testKey";
        String component = "myComponent";

        // Register the component – this uses startOfLife which is part of the public API
        tracker.startOfLife(key, component);
        assertEquals("Component should be registered", component, tracker.getComponent(key));

        // End of life for the registered component
        tracker.endOfLife(key);
        assertNull("Component should be removed after endOfLife", tracker.getComponent(key));

        // Calling endOfLife again on the same (now absent) key must be a no‑op and must not throw
        tracker.endOfLife(key);
        assertNull("Component should still be absent after a second endOfLife call", tracker.getComponent(key));
    }
}
