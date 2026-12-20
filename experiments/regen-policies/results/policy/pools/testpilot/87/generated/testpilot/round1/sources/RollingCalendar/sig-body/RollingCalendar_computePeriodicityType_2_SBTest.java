package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        // ----- 1. Valid daily pattern -----
        RollingCalendar dailyCalendar = new RollingCalendar();
        dailyCalendar.setDatePattern("yyyy-MM-dd"); // pattern that changes each day
        PeriodicityType dailyType = dailyCalendar.computePeriodicityType();
        assertEquals("Pattern \"yyyy-MM-dd\" should be recognised as daily (TOP_OF_DAY)",
                PeriodicityType.TOP_OF_DAY, dailyType);

        // ----- 2. Valid hourly pattern -----
        RollingCalendar hourlyCalendar = new RollingCalendar();
        hourlyCalendar.setDatePattern("yyyy-MM-dd_HH"); // pattern that changes each hour
        PeriodicityType hourlyType = hourlyCalendar.computePeriodicityType();
        assertEquals("Pattern \"yyyy-MM-dd_HH\" should be recognised as hourly (TOP_OF_HOUR)",
                PeriodicityType.TOP_OF_HOUR, hourlyType);

        // ----- 3. Erroneous pattern (does not change with any period) -----
        RollingCalendar erroneousCalendar = new RollingCalendar();
        erroneousCalendar.setDatePattern("''"); // constant string, never changes
        PeriodicityType erroneousType = erroneousCalendar.computePeriodicityType();
        assertEquals("A constant pattern should be classified as ERRONEOUS",
                PeriodicityType.ERRONEOUS, erroneousType);
    }
}
