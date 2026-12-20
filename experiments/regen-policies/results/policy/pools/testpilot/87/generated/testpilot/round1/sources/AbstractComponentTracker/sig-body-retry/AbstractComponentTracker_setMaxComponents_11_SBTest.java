package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractComponentTracker#setMaxComponents(int)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code AbstractComponentTracker} has an additional abstract method {@code isComponentStale(Object)},
 *       which was not implemented in the dummy subclass.</li>
 *   <li>The constant {@code CoreConstants.UNBOUNDED} is not available in the version of Logback used for the
 *       kata, causing compilation errors.</li>
 * </ul>
 *
 * This fixed version implements the missing method and uses {@code Integer.MAX_VALUE} (the value of
 * {@code UNBOUNDED}) directly, keeping the test logic unchanged.
 */
public class AbstractComponentTracker_setMaxComponents_11_SBTest {

    /** Minimal concrete implementation to allow instantiation of {@link AbstractComponentTracker}. */
    private static class DummyTracker extends AbstractComponentTracker {
        @Override
        public void addComponent(Object component) {
            // no‑op for testing
        }

        @Override
        public void removeComponent(Object component) {
            // no‑op for testing
        }

        @Override
        public boolean isComponentStale(Object component) {
            // For the purpose of this test the staleness check is irrelevant.
            return false;
        }
    }

    @Test
    public void testSetMaxComponents() throws Exception {
        DummyTracker tracker = new DummyTracker();

        // Access the private field that stores the max components limit.
        Field maxField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxField.setAccessible(true);

        // Verify the default value (should be UNBOUNDED, i.e., Integer.MAX_VALUE).
        int defaultMax = (int) maxField.get(tracker);
        assertEquals(Integer.MAX_VALUE, defaultMax);

        // Change to a positive limit and verify.
        tracker.setMaxComponents(10);
        int afterSet = (int) maxField.get(tracker);
        assertEquals(10, afterSet);

        // Reset to UNBOUNDED and verify again.
        tracker.setMaxComponents(Integer.MAX_VALUE);
        int afterReset = (int) maxField.get(tracker);
        assertEquals(Integer.MAX_VALUE, afterReset);
    }
}
