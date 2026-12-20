package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_setMaxComponents_11_STest {

    @Test
    public void testSetMaxComponents() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            // No abstract methods to implement for this test
        };

        // By default the tracker should allow an unbounded number of components
        assertEquals("Default maxComponents should be UNBOUNDED",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // Set a specific positive limit and verify it is stored correctly
        int limited = 10;
        tracker.setMaxComponents(limited);
        assertEquals("maxComponents should be updated to the supplied value",
                limited, tracker.getMaxComponents());

        // Reset to the special UNBOUNDED constant and verify again
        tracker.setMaxComponents(CoreConstants.UNBOUNDED);
        assertEquals("maxComponents should be reset to UNBOUNDED",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());
    }
}
