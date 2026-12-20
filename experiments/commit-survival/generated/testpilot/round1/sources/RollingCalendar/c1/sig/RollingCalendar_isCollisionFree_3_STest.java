package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_STest {

    @Test
    public void testIsCollisionFree() {
        // A pattern that includes at least the year, month and day is collision‑free.
        RollingCalendar dailyCalendar = new RollingCalendar("yyyy-MM-dd", TimeZone.getDefault(), Locale.getDefault());
        assertTrue("Pattern \"yyyy-MM-dd\" should be collision‑free", dailyCalendar.isCollisionFree());

        // A pattern that only contains the year will generate the same file name for an entire year → not collision‑free.
        RollingCalendar yearlyCalendar = new RollingCalendar("yyyy", TimeZone.getDefault(), Locale.getDefault());
        assertFalse("Pattern \"yyyy\" should NOT be collision‑free", yearlyCalendar.isCollisionFree());

        // A pattern that includes milliseconds is also collision‑free (even more precise).
        RollingCalendar milliCalendar = new RollingCalendar("yyyy-MM-dd_HH-mm-ss.SSS", TimeZone.getDefault(), Locale.getDefault());
        assertTrue("Pattern \"yyyy-MM-dd_HH-mm-ss.SSS\" should be collision‑free", milliCalendar.isCollisionFree());
    }
}
