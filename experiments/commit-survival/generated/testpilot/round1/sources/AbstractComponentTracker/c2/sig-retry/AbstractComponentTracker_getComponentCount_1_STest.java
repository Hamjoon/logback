package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getComponentCount_1_STest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} used only for testing.
     * It implements the required {@code isComponentStale} method (always returns {@code false})
     * and exposes the protected {@code addComponent} / {@code removeComponent} methods
     * via public wrappers.
     */
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        public void add(Object component) {
            addComponent(component);
        }

        public void remove(Object component) {
            removeComponent(component);
        }
    }

    /**
     * Verifies that {@link AbstractComponentTracker#getComponentCount()} correctly reflects
     * the number of components added and removed via the protected {@code addComponent}
     * and {@code removeComponent} methods.
     */
    @Test
    public void testGetComponentCount() {
        // Create a concrete instance that exposes the protected add/remove methods
        TestTracker tracker = new TestTracker();

        // Initially the count must be zero
        assertEquals("Initial component count should be 0", 0, tracker.getComponentCount());

        // Add two distinct components
        Object compA = new Object();
        Object compB = new Object();
        tracker.add(compA);
        tracker.add(compB);

        // Count should now be 2
        assertEquals("Component count after adding two components should be 2", 2, tracker.getComponentCount());

        // Adding the same component again must not increase the count (set semantics)
        tracker.add(compA);
        assertEquals("Component count should remain 2 after adding duplicate component", 2, tracker.getComponentCount());

        // Remove one component
        tracker.remove(compA);
        assertEquals("Component count after removing one component should be 1", 1, tracker.getComponentCount());

        // Remove the remaining component
        tracker.remove(compB);
        assertEquals("Component count after removing all components should be 0", 0, tracker.getComponentCount());
    }
}
