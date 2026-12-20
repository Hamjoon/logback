package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractComponentTracker#setMaxComponents(int)}.
 * The test creates a concrete instance of the abstract class, implements the
 * required {@code isComponentStale} method, invokes the setter and verifies
 * (via reflection) that the internal {@code maxComponents} field is updated
 * accordingly.
 */
public class AbstractComponentTracker_setMaxComponents_11_SBTest {

    @Test
    public void testSetMaxComponents() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test the staleness check is irrelevant.
                return false;
            }
        };

        // Access the private 'maxComponents' field via reflection.
        Field maxComponentsField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxComponentsField.setAccessible(true);

        // Verify the default value (should be CoreConstants.UNBOUNDED, but we don't assert it
        // because the default may differ across Logback versions).
        int defaultValue = (int) maxComponentsField.get(tracker);
        assertTrue("Default maxComponents should be non‑negative", defaultValue >= 0);

        // Set a new value and verify that the field reflects the change.
        int newLimit = 7;
        tracker.setMaxComponents(newLimit);
        int updatedValue = (int) maxComponentsField.get(tracker);
        assertEquals("maxComponents should be updated to the value passed to setMaxComponents",
                     newLimit, updatedValue);
    }
}
