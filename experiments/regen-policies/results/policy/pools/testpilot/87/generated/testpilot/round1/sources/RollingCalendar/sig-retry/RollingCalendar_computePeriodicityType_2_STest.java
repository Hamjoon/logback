package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link RollingCalendar#computePeriodicityType()}.
 */
public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        // Daily pattern → TOP_OF_DAY
        RollingCalendar daily = new RollingCalendar("'.'yyyy-MM-dd");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                daily.computePeriodicityType());

        // Hourly pattern → TOP_OF_HOUR
        RollingCalendar hourly = new RollingCalendar("'.'yyyy-MM-dd_HH");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                hourly.computePeriodicityType());

        // Minutely pattern → TOP_OF_MINUTE
        RollingCalendar minutely = new RollingCalendar("'.'yyyy-MM-dd_HH-mm");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                minutely.computePeriodicityType());

        // Monthly pattern → TOP_OF_MONTH
        RollingCalendar monthly = new RollingCalendar("'.'yyyy-MM");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                monthly.computePeriodicityType());

        // Yearly pattern → TOP_OF_YEAR
        RollingCalendar yearly = new RollingCalendar("'.'yyyy");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_YEAR,
                yearly.computePeriodicityType());
    }
}
