package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        // Daily rollover
        RollingCalendar daily = new RollingCalendar("yyyy-MM-dd");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                daily.computePeriodicityType());

        // Hourly rollover
        RollingCalendar hourly = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                hourly.computePeriodicityType());

        // Minutely rollover
        RollingCalendar minutely = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                minutely.computePeriodicityType());

        // Monthly rollover
        RollingCalendar monthly = new RollingCalendar("yyyy-MM");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                monthly.computePeriodicityType());

        // Yearly rollover
        RollingCalendar yearly = new RollingCalendar("yyyy");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_YEAR,
                yearly.computePeriodicityType());
    }
}
