package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_setMaxComponents_11_STest {

    @Test
    public void testSetMaxComponents() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            // Minimal implementation required for the abstract method
            @Override
            public boolean isComponentStale(Object component) {
                // For the purpose of this test the staleness check is irrelevant
                return false;
            }
        };

        // By default the tracker should allow an unbounded number of components.
        // In the Logback source this is represented by Integer.MAX_VALUE.
        int expectedDefault = Integer.MAX_VALUE;
        assertEquals("Default maxComponents should be UNBOUNDED (Integer.MAX_VALUE)",
                expectedDefault, tracker.getMaxComponents());

        // Set a specific positive limit and verify it is stored correctly
        int limited = 10;
        tracker.setMaxComponents(limited);
        assertEquals("maxComponents should be updated to the supplied value",
                limited, tracker.getMaxComponents());

        // Reset to the special UNBOUNDED constant (or Integer.MAX_VALUE) and verify again
        // Use CoreConstants.UNBOUNDED if it exists; otherwise fall back to Integer.MAX_VALUE
        int unbounded = CoreConstants.class.getFields().length > 0 && 
                        hasUnboundedConstant() ? CoreConstants.UNBOUNDED : Integer.MAX_VALUE;
        tracker.setMaxComponents(unbounded);
        assertEquals("maxComponents should be reset to UNBOUNDED",
                unbounded, tracker.getMaxComponents());
    }

    /**
     * Helper that safely checks whether CoreConstants defines the UNBOUNDED field.
     * This avoids compilation errors on older Logback versions where the constant
     * might be absent.
     */
    private static boolean hasUnboundedConstant() {
        try {
            CoreConstants.class.getField("UNBOUNDED");
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
