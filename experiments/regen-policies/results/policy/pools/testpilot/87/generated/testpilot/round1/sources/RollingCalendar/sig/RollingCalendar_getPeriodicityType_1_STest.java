package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_getPeriodicityType_1_STest {

    @Test
    public void testGetPeriodicityType() {
        RollingCalendar rc = new RollingCalendar();

        // Pattern that should resolve to daily rollover (top of day)
        rc.setDatePattern("yyyy-MM-dd");
        assertEquals("Pattern \"yyyy-MM-dd\" should map to TOP_OF_DAY",
                PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());

        // Pattern that should resolve to hourly rollover (top of hour)
        rc.setDatePattern("yyyy-MM-dd-HH");
        assertEquals("Pattern \"yyyy-MM-dd-HH\" should map to TOP_OF_HOUR",
                PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());

        // Pattern that should resolve to minute‑level rollover (top of minute)
        rc.setDatePattern("yyyy-MM-dd-HH-mm");
        assertEquals("Pattern \"yyyy-MM-dd-HH-mm\" should map to TOP_OF_MINUTE",
                PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }
}
