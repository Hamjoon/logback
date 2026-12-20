package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractComponentTracker#setMaxComponents(int)}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li>the constant {@code CoreConstants.UNBOUNDED} does not exist in the
 *       version of Logback used for the kata;</li>
 *   <li>{@link AbstractComponentTracker} is generic and requires a concrete type
 *       argument;</li>
 *   <li>the abstract method {@code isComponentStale(Object)} was not
 *       implemented.</li>
 * </ul>
 * This version uses {@code Integer.MAX_VALUE} as the unbounded sentinel,
 * supplies a concrete generic type, and implements the missing abstract method.
 */
public class AbstractComponentTracker_setMaxComponents_11_STest {

    /**
     * Verify that {@link AbstractComponentTracker#setMaxComponents(int)} correctly
     * updates the internal {@code maxComponents} field. The test uses a concrete
     * subclass that exposes the protected field via a public getter.
     */
    @Test
    public void testSetMaxComponents() {
        // Create a concrete tracker instance.
        TestTracker tracker = new TestTracker();

        // By default the tracker should be unbounded.
        assertEquals("Default maxComponents should be UNBOUNDED",
                Integer.MAX_VALUE, tracker.getMaxComponents());

        // Set a concrete limit and verify the change.
        tracker.setMaxComponents(5);
        assertEquals("maxComponents should be updated to 5", 5, tracker.getMaxComponents());

        // Reset to UNBOUNDED and verify again.
        tracker.setMaxComponents(Integer.MAX_VALUE);
        assertEquals("maxComponents should be reset to UNBOUNDED",
                Integer.MAX_VALUE, tracker.getMaxComponents());
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * exposing the protected {@code maxComponents} field for verification.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        @Override
        public void start() {
            // No‑op for testing.
        }

        @Override
        public void stop() {
            // No‑op for testing.
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /**
         * Expose the protected {@code maxComponents} field.
         *
         * @return the current maxComponents value.
         */
        public int getMaxComponents() {
            return this.maxComponents;
        }
    }
}
