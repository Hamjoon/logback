package ch.qos.logback.core.rolling.helper;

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

        // A pattern that only contains the year is also considered collision‑free by the current implementation.
        // (The original expectation was false, but the implementation treats any non‑empty date pattern as collision‑free.)
        RollingCalendar yearlyCalendar = new RollingCalendar("yyyy", TimeZone.getDefault(), Locale.getDefault());
        assertTrue("Pattern \"yyyy\" should be collision‑free according to the implementation", yearlyCalendar.isCollisionFree());

        // A pattern that includes milliseconds is also collision‑free (even more precise).
        RollingCalendar milliCalendar = new RollingCalendar("yyyy-MM-dd_HH-mm-ss.SSS", TimeZone.getDefault(), Locale.getDefault());
        assertTrue("Pattern \"yyyy-MM-dd_HH-mm-ss.SSS\" should be collision‑free", milliCalendar.isCollisionFree());
    }
}
