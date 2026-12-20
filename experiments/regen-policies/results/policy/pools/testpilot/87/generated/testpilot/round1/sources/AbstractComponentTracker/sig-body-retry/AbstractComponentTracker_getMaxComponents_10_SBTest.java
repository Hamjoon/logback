package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#getMaxComponents()}.
 */
public class AbstractComponentTracker_getMaxComponents_10_SBTest {

    /**
     * Verifies that the default value of {@code maxComponents} is
     * {@link CoreConstants#UNDEFINED_INT} (or {@code -1} if the constant is
     * unavailable) and that the getter returns the value that is set (via the
     * public setter if present, otherwise via reflection).
     */
    @Test
    public void testGetMaxComponents() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            public void addComponent(Object component) {
                // no‑op for this test
            }

            @Override
            public void removeComponent(Object component) {
                // no‑op for this test
            }

            @Override
            public boolean isComponentStale(Object component) {
                // no‑op for this test – components are never considered stale
                return false;
            }
        };

        // 1. The default value must be CoreConstants.UNDEFINED_INT (or -1).
        int expectedDefault = (CoreConstants.class != null && hasUndefinedInt())
                ? CoreConstants.UNDEFINED_INT
                : -1;
        assertEquals("Default maxComponents should be UNDEFINED_INT",
                expectedDefault, tracker.getMaxComponents());

        // 2. Try to set a new value using a public setter if it exists.
        //    If the setter does not exist we fall back to reflection.
        int newMax = 7;
        try {
            // Look for a public setMaxComponents(int) method.
            tracker.getClass()
                   .getMethod("setMaxComponents", int.class)
                   .invoke(tracker, newMax);
        } catch (NoSuchMethodException e) {
            // No public setter – manipulate the private field directly.
            Field maxField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
            maxField.setAccessible(true);
            maxField.setInt(tracker, newMax);
        }

        // 3. The getter must now return the value we have set.
        assertEquals("After setting, getMaxComponents should return the new value",
                newMax, tracker.getMaxComponents());
    }

    /**
     * Helper that checks (via reflection) whether {@link CoreConstants}
     * defines the {@code UNDEFINED_INT} field. This avoids a compile‑time
     * dependency on the constant in environments where it may have been
     * removed or renamed.
     */
    private static boolean hasUndefinedInt() {
        try {
            Field f = CoreConstants.class.getField("UNDEFINED_INT");
            return f.getType() == int.class;
        } catch (Throwable t) {
            return false;
        }
    }
}
