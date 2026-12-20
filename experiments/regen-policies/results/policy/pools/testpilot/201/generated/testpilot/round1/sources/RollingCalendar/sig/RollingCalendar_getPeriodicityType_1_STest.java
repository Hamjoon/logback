package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_getPeriodicityType_1_STest {

    @Test
    public void testGetPeriodicityType() {
        // Daily pattern – should resolve to TOP_OF_DAY
        RollingCalendar dailyCalendar = new RollingCalendar("'.'yyyy-MM-dd");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                dailyCalendar.getPeriodicityType());

        // Hourly pattern – should resolve to TOP_OF_HOUR
        RollingCalendar hourlyCalendar = new RollingCalendar("'.'yyyy-MM-dd_HH");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                hourlyCalendar.getPeriodicityType());

        // Minutely pattern – should resolve to TOP_OF_MINUTE
        RollingCalendar minuteCalendar = new RollingCalendar("'.'yyyy-MM-dd_HH-mm");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                minuteCalendar.getPeriodicityType());

        // An invalid/unsupported pattern – should resolve to ERRONEOUS
        RollingCalendar erroneousCalendar = new RollingCalendar("invalidPattern");
        assertEquals(RollingCalendar.PeriodicityType.ERRONEOUS,
                erroneousCalendar.getPeriodicityType());
    }
}
