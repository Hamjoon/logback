package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        // Scenario 1: a valid date pattern that should resolve to TOP_OF_DAY
        RollingCalendar rcDay = new RollingCalendar();
        rcDay.setDatePattern("yyyy-MM-dd"); // day‑level pattern
        RollingCalendar.PeriodicityType resultDay = rcDay.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY, resultDay);

        // Scenario 2: a null pattern should yield ERRONEOUS
        RollingCalendar rcErr = new RollingCalendar();
        rcErr.setDatePattern(null);
        RollingCalendar.PeriodicityType resultErr = rcErr.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.ERRONEOUS, resultErr);
    }
}
