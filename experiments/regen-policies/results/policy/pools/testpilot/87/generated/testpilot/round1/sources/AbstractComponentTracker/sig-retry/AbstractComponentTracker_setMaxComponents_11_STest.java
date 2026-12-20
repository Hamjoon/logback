package ch.qos.logback.core.spi;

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
        // Minimal concrete implementation of the abstract class.
        class TestTracker extends AbstractComponentTracker {
            // -----------------------------------------------------------------
            // AbstractComponentTracker requires the following methods to be
            // implemented. They are not relevant for this test, so we provide
            // trivial implementations.
            // -----------------------------------------------------------------
            @Override
            public void addComponent(Object component) {
                // no‑op
            }

            @Override
            public void removeComponent(Object component) {
                // no‑op
            }

            @Override
            public int getComponentCount() {
                return 0;
            }

            @Override
            public boolean isComponentStale(Object component) {
                // For the purpose of this test we consider no component stale.
                return false;
            }
        }

        TestTracker tracker = new TestTracker();

        // The default value should be UNBOUNDED (i.e. Integer.MAX_VALUE).
        assertEquals(Integer.MAX_VALUE, tracker.getMaxComponents());

        // Set a valid positive maximum and verify it is stored.
        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents());

        // Attempt to set an invalid (negative) maximum; the value must stay unchanged.
        tracker.setMaxComponents(-3);
        assertEquals(7, tracker.getMaxComponents());
    }
}
