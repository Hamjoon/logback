package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        RollingCalendar rc = new RollingCalendar();

        // Pattern that changes every minute -> TOP_OF_MINUTE
        rc.setDatePattern("yyyy-MM-dd_HH-mm");
        RollingCalendar.PeriodicityType type = rc.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE, type);

        // Pattern that changes only daily -> TOP_OF_DAY
        rc.setDatePattern("yyyy-MM-dd");
        type = rc.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY, type);

        // Null pattern should be considered erroneous
        rc.setDatePattern(null);
        type = rc.computePeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.ERRONEOUS, type);
    }
}
