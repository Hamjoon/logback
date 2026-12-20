package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setMaxComponents(int)}.
 */
public class AbstractComponentTracker_setMaxComponents_11_SBTest {

    /**
     * Verifies that {@code setMaxComponents} correctly updates the internal
     * {@code maxComponents} field. The test also checks that the special constant
     * representing an unbounded limit (value {@code -1}) is accepted.
     *
     * @throws Exception if reflection fails
     */
    @Test
    public void testSetMaxComponents() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test the staleness check is irrelevant.
                return false;
            }
        };

        // First, set a regular positive limit and verify the field value.
        int positiveLimit = 7;
        tracker.setMaxComponents(positiveLimit);
        Field maxField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxField.setAccessible(true);
        int storedValue = (int) maxField.get(tracker);
        assertEquals("maxComponents should be updated to the positive limit", positiveLimit, storedValue);

        // Next, set the special unbounded constant (-1) and verify the field value.
        int unbounded = -1; // CoreConstants.UNBOUNDED is not available in this version.
        tracker.setMaxComponents(unbounded);
        storedValue = (int) maxField.get(tracker);
        assertEquals("maxComponents should accept the unbounded value (-1)", unbounded, storedValue);
    }
}
