package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        // ----- 1. Valid daily pattern -----
        RollingCalendar dailyCalendar = new RollingCalendar("yyyy-MM-dd"); // pattern that changes each day
        Object dailyType = dailyCalendar.computePeriodicityType();
        assertEquals("Pattern \"yyyy-MM-dd\" should be recognised as daily (TOP_OF_DAY)",
                "TOP_OF_DAY", dailyType.toString());

        // ----- 2. Valid hourly pattern -----
        RollingCalendar hourlyCalendar = new RollingCalendar("yyyy-MM-dd_HH"); // pattern that changes each hour
        Object hourlyType = hourlyCalendar.computePeriodicityType();
        assertEquals("Pattern \"yyyy-MM-dd_HH\" should be recognised as hourly (TOP_OF_HOUR)",
                "TOP_OF_HOUR", hourlyType.toString());

        // ----- 3. Erroneous pattern (does not change with any period) -----
        RollingCalendar erroneousCalendar = new RollingCalendar("''"); // constant string, never changes
        Object erroneousType = erroneousCalendar.computePeriodicityType();
        assertEquals("A constant pattern should be classified as ERRONEOUS",
                "ERRONEOUS", erroneousType.toString());
    }
}
