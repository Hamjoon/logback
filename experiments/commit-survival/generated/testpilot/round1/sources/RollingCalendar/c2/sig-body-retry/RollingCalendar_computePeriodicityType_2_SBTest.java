package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        // Pattern that changes every minute -> TOP_OF_MINUTE
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm");
        RollingCalendar.PeriodicityType type = rc.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE, type);

        // Pattern that changes only daily -> TOP_OF_DAY
        rc = new RollingCalendar("yyyy-MM-dd");
        type = rc.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY, type);

        // Null pattern should be considered erroneous
        rc = new RollingCalendar((String) null);
        type = rc.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.ERRONEOUS, type);
    }
}
