package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link RollingCalendar#isCollisionFree()}.
 */
public class RollingCalendar_isCollisionFree_3_STest {

    @Test
    public void testIsCollisionFree() {
        // 1. A date pattern that does NOT contain a '/' should be collision‑free.
        RollingCalendar rc1 = new RollingCalendar("yyyy-MM-dd");
        assertTrue("Pattern without '/' should be collision‑free", rc1.isCollisionFree());

        // 2. A date pattern that contains a '/' (i.e. creates sub‑directories) is NOT collision‑free.
        RollingCalendar rc2 = new RollingCalendar("yyyy/MM/dd");
        assertFalse("Pattern with '/' should NOT be collision‑free", rc2.isCollisionFree());
    }
}
