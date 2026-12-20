package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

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
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // Set a concrete limit and verify the change.
        tracker.setMaxComponents(5);
        assertEquals("maxComponents should be updated to 5", 5, tracker.getMaxComponents());

        // Reset to UNBOUNDED and verify again.
        tracker.setMaxComponents(CoreConstants.UNBOUNDED);
        assertEquals("maxComponents should be reset to UNBOUNDED",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * exposing the protected {@code maxComponents} field for verification.
     */
    private static class TestTracker extends AbstractComponentTracker {

        @Override
        public void start() {
            // No‑op for testing.
        }

        @Override
        public void stop() {
            // No‑op for testing.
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
