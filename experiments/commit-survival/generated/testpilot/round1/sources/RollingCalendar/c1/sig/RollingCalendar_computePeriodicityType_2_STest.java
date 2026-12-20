package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        // ContextAwareBase can be used directly; it does not require a real Context for this test.
        ContextAwareBase context = new ContextAwareBase();

        // Pattern that includes minutes → TOP_OF_MINUTE
        RollingCalendar rcMinute = new RollingCalendar("yyyy-MM-dd_HH-mm", context);
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                rcMinute.computePeriodicityType());

        // Pattern that includes only hour → TOP_OF_HOUR
        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd_HH", context);
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                rcHour.computePeriodicityType());

        // Pattern that includes only day → TOP_OF_DAY
        RollingCalendar rcDay = new RollingCalendar("yyyy-MM-dd", context);
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                rcDay.computePeriodicityType());

        // Pattern that includes week number → TOP_OF_WEEK
        RollingCalendar rcWeek = new RollingCalendar("yyyy-ww", context);
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_WEEK,
                rcWeek.computePeriodicityType());

        // Pattern that includes only month → TOP_OF_MONTH
        RollingCalendar rcMonth = new RollingCalendar("yyyy-MM", context);
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                rcMonth.computePeriodicityType());
    }
}
