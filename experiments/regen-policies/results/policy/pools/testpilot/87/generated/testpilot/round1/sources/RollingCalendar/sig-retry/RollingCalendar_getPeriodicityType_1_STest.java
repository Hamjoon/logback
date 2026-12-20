package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_getPeriodicityType_1_STest {

    @Test
    public void testGetPeriodicityType() {
        // Pattern that should resolve to daily rollover (top of day)
        RollingCalendar rcDay = new RollingCalendar("yyyy-MM-dd");
        assertEquals("TOP_OF_DAY", rcDay.getPeriodicityType().toString());

        // Pattern that should resolve to hourly rollover (top of hour)
        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals("TOP_OF_HOUR", rcHour.getPeriodicityType().toString());

        // Pattern that should resolve to minute‑level rollover (top of minute)
        RollingCalendar rcMinute = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals("TOP_OF_MINUTE", rcMinute.getPeriodicityType().toString());
    }
}
