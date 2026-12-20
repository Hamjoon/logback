package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getMaxComponents_10_SBTest {

    /**
     * Verifies that {@link AbstractComponentTracker#getMaxComponents()} returns the
     * correct default value and that the value can be changed via the public
     * {@code setMaxComponents(int)} mutator.
     */
    @Test
    public void testGetMaxComponents() {
        // Create a minimal concrete implementation of the abstract class.
        class TestTracker extends AbstractComponentTracker<Object> {
            @Override
            public void addComponent(Object component) {
                // no‑op for this test
            }

            @Override
            public void removeComponent(Object component) {
                // no‑op for this test
            }

            @Override
            public int getComponentCount() {
                return 0; // not relevant for this test
            }
        }

        TestTracker tracker = new TestTracker();

        // 1. Verify the default value (should be UNBOUNDED as defined in CoreConstants)
        assertEquals("Default maxComponents should be UNBOUNDED",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // 2. Change the maxComponents value and verify the getter reflects the change
        int newLimit = 7;
        tracker.setMaxComponents(newLimit);
        assertEquals("maxComponents should reflect the value set via setMaxComponents",
                newLimit, tracker.getMaxComponents());
    }
}
