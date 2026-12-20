package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#getComponentCount()}.
 */
public class AbstractComponentTracker_getComponentCount_1_STest {

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * that simply inherits the default behaviour.
     */
    private static class TestTracker extends AbstractComponentTracker {
        // No additional behaviour required for the test.
    }

    @Test
    public void testGetComponentCount() {
        TestTracker tracker = new TestTracker();

        // Initially no components have been registered.
        assertEquals("Component count should be zero initially", 0, tracker.getComponentCount());

        // Add a first component.
        tracker.addComponent("first");
        assertEquals("Component count should be one after adding first component", 1, tracker.getComponentCount());

        // Add a second, distinct component.
        tracker.addComponent("second");
        assertEquals("Component count should be two after adding second component", 2, tracker.getComponentCount());

        // Adding the same component name again should not increase the count
        // because the tracker keeps a single entry per distinct component name.
        tracker.addComponent("first");
        assertEquals("Component count should remain two after re‑adding an existing component", 2, tracker.getComponentCount());

        // Remove one component.
        tracker.removeComponent("first");
        assertEquals("Component count should be one after removing one component", 1, tracker.getComponentCount());

        // Removing the remaining component brings the count back to zero.
        tracker.removeComponent("second");
        assertEquals("Component count should be zero after removing all components", 0, tracker.getComponentCount());

        // Verify that the method never returns a negative value.
        tracker.removeComponent("non‑existent");
        assertThat("Component count should never be negative", tracker.getComponentCount(), Matchers.greaterThanOrEqualTo(0));
    }
}
