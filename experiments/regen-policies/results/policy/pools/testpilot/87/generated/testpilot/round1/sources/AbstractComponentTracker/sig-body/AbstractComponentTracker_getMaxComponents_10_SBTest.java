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
     * {@link CoreConstants#UNDEFINED_INT} and that the getter returns the
     * value that is set (via the public setter if present, otherwise via
     * reflection).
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
        };

        // 1. The default value must be CoreConstants.UNDEFINED_INT.
        assertEquals("Default maxComponents should be UNDEFINED_INT",
                CoreConstants.UNDEFINED_INT, tracker.getMaxComponents());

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
}
