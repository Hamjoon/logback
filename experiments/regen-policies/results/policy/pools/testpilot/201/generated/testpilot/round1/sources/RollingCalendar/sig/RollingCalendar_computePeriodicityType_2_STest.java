package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        RollingCalendar rc = new RollingCalendar();

        // Daily rollover
        rc.setDatePattern("yyyy-MM-dd");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY,
                rc.computePeriodicityType());

        // Hourly rollover
        rc.setDatePattern("yyyy-MM-dd-HH");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                rc.computePeriodicityType());

        // Minutely rollover
        rc.setDatePattern("yyyy-MM-dd-HH-mm");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                rc.computePeriodicityType());

        // Monthly rollover
        rc.setDatePattern("yyyy-MM");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                rc.computePeriodicityType());

        // Yearly rollover
        rc.setDatePattern("yyyy");
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_YEAR,
                rc.computePeriodicityType());
    }
}
