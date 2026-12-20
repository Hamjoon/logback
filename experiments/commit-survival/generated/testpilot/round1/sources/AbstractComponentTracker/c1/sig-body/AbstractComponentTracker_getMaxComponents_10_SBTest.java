package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getMaxComponents_10_SBTest {

    @Test
    public void testGetMaxComponents() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        AbstractComponentTracker tracker = new AbstractComponentTracker() {};

        // Verify the default value (should be UNBOUNDED)
        assertEquals(CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // Change the maxComponents value and verify the getter reflects the change
        int newMax = 42;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents());
    }
}
