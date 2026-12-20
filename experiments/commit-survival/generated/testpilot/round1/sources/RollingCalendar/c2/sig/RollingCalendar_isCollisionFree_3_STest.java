package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_STest {

    @Test
    public void testIsCollisionFree() {
        // A pattern that contains a date conversion should be collision‑free
        RollingCalendar rcWithDate = new RollingCalendar();
        rcWithDate.setDatePattern("log-%d{yyyy-MM-dd}.txt");
        rcWithDate.start();
        assertTrue("Pattern with a date conversion must be collision‑free",
                rcWithDate.isCollisionFree());

        // A pattern that does NOT contain any date conversion will cause collisions
        RollingCalendar rcWithoutDate = new RollingCalendar();
        rcWithoutDate.setDatePattern("log.txt");
        rcWithoutDate.start();
        assertFalse("Pattern without a date conversion must NOT be collision‑free",
                rcWithoutDate.isCollisionFree());
    }
}
