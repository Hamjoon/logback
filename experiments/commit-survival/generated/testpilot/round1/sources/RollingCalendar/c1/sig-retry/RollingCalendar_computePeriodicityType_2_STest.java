package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        // Pattern that includes minutes → TOP_OF_MINUTE
        RollingCalendar rcMinute = new RollingCalendar("yyyy-MM-dd_HH-mm");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                rcMinute.computePeriodicityType());

        // Pattern that includes only hour → TOP_OF_HOUR
        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd_HH");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                rcHour.computePeriodicityType());

        // Pattern that includes only day → TOP_OF_DAY
        RollingCalendar rcDay = new RollingCalendar("yyyy-MM-dd");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                rcDay.computePeriodicityType());

        // Pattern that includes week number → TOP_OF_WEEK
        RollingCalendar rcWeek = new RollingCalendar("yyyy-ww");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_WEEK,
                rcWeek.computePeriodicityType());

        // Pattern that includes only month → TOP_OF_MONTH
        RollingCalendar rcMonth = new RollingCalendar("yyyy-MM");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                rcMonth.computePeriodicityType());
    }
}
