package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link RollingCalendar#getPeriodicityType()}.
 */
public class RollingCalendar_getPeriodicityType_1_STest {

    @Test
    public void testGetPeriodicityType() {
        // Daily pattern → TOP_OF_DAY
        RollingCalendar daily = new RollingCalendar("'.'yyyy-MM-dd");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY, daily.getPeriodicityType());

        // Hourly pattern → TOP_OF_HOUR
        RollingCalendar hourly = new RollingCalendar("'.'yyyy-MM-dd_HH");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR, hourly.getPeriodicityType());

        // Minutely pattern → TOP_OF_MINUTE
        RollingCalendar minutely = new RollingCalendar("'.'yyyy-MM-dd_HH-mm");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE, minutely.getPeriodicityType());

        // Weekly pattern (week of year) → TOP_OF_WEEK
        RollingCalendar weekly = new RollingCalendar("'.'yyyy-ww");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_WEEK, weekly.getPeriodicityType());

        // Monthly pattern → TOP_OF_MONTH
        RollingCalendar monthly = new RollingCalendar("'.'yyyy-MM");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MONTH, monthly.getPeriodicityType());
    }
}
