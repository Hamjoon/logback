package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_SBTest {

    @Test
    public void testIsCollisionFree() {
        // Create a RollingCalendar instance with a pattern that cannot cause any collisions.
        RollingCalendar rc = new RollingCalendar();
        // The context is required for the internal logger; a simple base instance is sufficient.
        rc.setContext(new ContextAwareBase());
        // Use a static file name (no date conversion tokens) so every collision check returns false.
        rc.setFileNamePattern("log.txt");

        // Verify that isCollisionFree() returns true for every supported PeriodicityType.
        for (PeriodicityType type : PeriodicityType.values()) {
            rc.setPeriodicityType(type);
            boolean collisionFree = rc.isCollisionFree();
            assertTrue("Expected collision‑free for PeriodicityType " + type, collisionFree);
        }
    }
}
