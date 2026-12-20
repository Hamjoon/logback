package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractComponentTracker#setMaxComponents(int)}.
 */
public class AbstractComponentTracker_setMaxComponents_11_SBTest {

    @Test
    public void testSetMaxComponents() throws Exception {
        // Create a concrete instance of the abstract class via an anonymous subclass.
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            // Provide a trivial implementation of the abstract method.
            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test the staleness check is irrelevant.
                return false;
            }
        };

        // Set a specific max component limit.
        int expectedMax = 7;
        tracker.setMaxComponents(expectedMax);

        // Use reflection to read the private/protected field 'maxComponents'.
        Field maxComponentsField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxComponentsField.setAccessible(true);
        int actualMax = (int) maxComponentsField.get(tracker);

        // Verify that the field was correctly updated.
        assertEquals("maxComponents should be set to the value passed to setMaxComponents",
                expectedMax, actualMax);

        // Also verify that setting to an unbounded value works.
        // Use Integer.MAX_VALUE directly to avoid dependence on CoreConstants.UNBOUNDED
        // which may not be present in all versions of logback.
        int unboundedValue = Integer.MAX_VALUE;
        tracker.setMaxComponents(unboundedValue);
        int unbounded = (int) maxComponentsField.get(tracker);
        assertEquals("maxComponents should be set to the unbounded value",
                unboundedValue, unbounded);
    }
}
