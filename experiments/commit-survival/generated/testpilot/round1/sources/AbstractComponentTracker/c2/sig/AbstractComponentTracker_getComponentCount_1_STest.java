package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getComponentCount_1_STest {

    /**
     * Verifies that {@link AbstractComponentTracker#getComponentCount()} correctly reflects
     * the number of components added and removed via the protected {@code addComponent}
     * and {@code removeComponent} methods.
     */
    @Test
    public void testGetComponentCount() {
        // Create a concrete instance that exposes the protected add/remove methods
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            public void add(Object o) {
                addComponent(o);
            }

            public void remove(Object o) {
                removeComponent(o);
            }
        };

        // Initially the count must be zero
        assertEquals("Initial component count should be 0", 0, tracker.getComponentCount());

        // Add two distinct components
        Object compA = new Object();
        Object compB = new Object();
        ((AbstractComponentTracker) tracker).add(compA);
        ((AbstractComponentTracker) tracker).add(compB);

        // Count should now be 2
        assertEquals("Component count after adding two components should be 2", 2, tracker.getComponentCount());

        // Adding the same component again must not increase the count (set semantics)
        ((AbstractComponentTracker) tracker).add(compA);
        assertEquals("Component count should remain 2 after adding duplicate component", 2, tracker.getComponentCount());

        // Remove one component
        ((AbstractComponentTracker) tracker).remove(compA);
        assertEquals("Component count after removing one component should be 1", 1, tracker.getComponentCount());

        // Remove the remaining component
        ((AbstractComponentTracker) tracker).remove(compB);
        assertEquals("Component count after removing all components should be 0", 0, tracker.getComponentCount());
    }
}
