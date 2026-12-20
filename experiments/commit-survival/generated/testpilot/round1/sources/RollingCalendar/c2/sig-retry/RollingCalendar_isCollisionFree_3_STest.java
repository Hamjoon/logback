package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_STest {

    @Test
    public void testIsCollisionFree() {
        // A pattern that contains a date conversion should be collision‑free
        RollingCalendar rcWithDate = new RollingCalendar("log-%d{yyyy-MM-dd}.txt");
        assertTrue("Pattern with a date conversion must be collision‑free",
                rcWithDate.isCollisionFree());

        // A pattern that does NOT contain any date conversion will cause collisions
        RollingCalendar rcWithoutDate = new RollingCalendar("log.txt");
        assertFalse("Pattern without a date conversion must NOT be collision‑free",
                rcWithoutDate.isCollisionFree());
    }
}
