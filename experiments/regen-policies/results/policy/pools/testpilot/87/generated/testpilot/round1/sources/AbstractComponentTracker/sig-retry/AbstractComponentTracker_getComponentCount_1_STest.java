package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getComponentCount_1_STest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} for testing.
     * <p>
     * The {@code getComponentName} method creates a unique key for each instance
     * using the class name and the identity hash code. The {@code isComponentStale}
     * method always returns {@code false} so that components are never considered
     * stale during the test.
     */
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        protected String getComponentName(Object component) {
            // Unique key per instance.
            return component.getClass().getName() + "@" + System.identityHashCode(component);
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never treat a component as stale.
            return false;
        }
    }

    @Test
    public void testGetComponentCount() {
        AbstractComponentTracker tracker = new TestTracker();

        // Initially the tracker should contain no components.
        assertEquals("Initial component count should be zero", 0, tracker.getComponentCount());

        Object compA = new Object();
        Object compB = new Object();

        // Add first component and verify count.
        tracker.addComponent(compA);
        assertEquals("Component count should be one after adding first component", 1, tracker.getComponentCount());

        // Add second component and verify count.
        tracker.addComponent(compB);
        assertEquals("Component count should be two after adding second component", 2, tracker.getComponentCount());

        // Adding the same component again must not increase the count (key is identical).
        tracker.addComponent(compA);
        assertEquals("Component count should remain two when adding duplicate component", 2, tracker.getComponentCount());

        // Remove first component and verify count.
        tracker.removeComponent(compA);
        assertEquals("Component count should be one after removing first component", 1, tracker.getComponentCount());

        // Remove second component and verify count returns to zero.
        tracker.removeComponent(compB);
        assertEquals("Component count should be zero after removing all components", 0, tracker.getComponentCount());
    }
}
