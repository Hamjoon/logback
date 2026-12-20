package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setMaxComponents(int)}.
 * The test creates a minimal concrete subclass of the abstract class,
 * invokes {@code setMaxComponents} with a valid value and verifies that the
 * internal {@code maxComponents} field is updated. It also verifies that a
 * negative argument causes an {@link IllegalArgumentException}.
 */
public class AbstractComponentTracker_setMaxComponents_11_STest {

    // Minimal concrete implementation required to instantiate the abstract class.
    private static class ConcreteTracker extends AbstractComponentTracker<Object> {
        @Override
        protected void addComponent(Object component) {
            // No‑op for testing
        }

        @Override
        protected void removeComponent(Object component) {
            // No‑op for testing
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test the component is never stale.
            return false;
        }
    }

    @Test
    public void testSetMaxComponents() throws Exception {
        ConcreteTracker tracker = new ConcreteTracker();

        // --------------------------------------------------------------------
        // 1. Valid value – the internal field should be updated.
        // --------------------------------------------------------------------
        int validMax = 7;
        tracker.setMaxComponents(validMax);

        // Use reflection to read the protected field 'maxComponents'.
        Field maxField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxField.setAccessible(true);
        int actual = (int) maxField.get(tracker);
        assertEquals("maxComponents should be set to the supplied value", validMax, actual);

        // --------------------------------------------------------------------
        // 2. Invalid (negative) value – should throw IllegalArgumentException.
        // --------------------------------------------------------------------
        try {
            tracker.setMaxComponents(-3);
            fail("Expected IllegalArgumentException for negative maxComponents");
        } catch (IllegalArgumentException e) {
            // Expected exception – optionally verify the message contains the illegal value.
            assertTrue("Exception message should mention negative value",
                    e.getMessage().contains("-3"));
        }

        // --------------------------------------------------------------------
        // 3. Special constant CoreConstants.UNBOUNDED – should be accepted.
        // --------------------------------------------------------------------
        // Use Integer.MAX_VALUE directly in case the CoreConstants version does not expose UNBOUNDED.
        int unboundedValue = Integer.MAX_VALUE;
        tracker.setMaxComponents(unboundedValue);
        int unbounded = (int) maxField.get(tracker);
        assertEquals("maxComponents should accept an unbounded value",
                unboundedValue, unbounded);
    }
}
