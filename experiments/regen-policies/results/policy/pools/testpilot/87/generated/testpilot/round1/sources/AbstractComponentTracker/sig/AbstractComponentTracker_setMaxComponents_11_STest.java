package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractComponentTracker#setMaxComponents(int)}.
 */
public class AbstractComponentTracker_setMaxComponents_11_STest {

    /**
     * Verifies that a positive value is stored correctly and that a negative
     * value does not alter the previously set maximum.
     */
    @Test
    public void testSetMaxComponents() {
        // Create a minimal concrete implementation of the abstract class.
        class TestTracker extends AbstractComponentTracker {
            // expose the protected field for verification
            int getMaxComponents() {
                return this.maxComponents;
            }

            // Abstract methods required by AbstractComponentTracker – they are
            // not relevant for this test, so they are left empty.
            @Override
            public void addComponent(Object component) { }

            @Override
            public void removeComponent(Object component) { }

            @Override
            public int getComponentCount() {
                return 0;
            }
        }

        TestTracker tracker = new TestTracker();

        // Default value should be UNBOUNDED (i.e., CoreConstants.UNBOUNDED)
        assertEquals(CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // Set a valid positive maximum and verify it is stored.
        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents());

        // Attempt to set an invalid (negative) maximum; the value must stay unchanged.
        tracker.setMaxComponents(-3);
        assertEquals(7, tracker.getMaxComponents());
    }
}
