package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // A date pattern that contains only year, month and day should resolve to TOP_OF_DAY
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        RollingCalendar.PeriodicityType actual = rc.getPeriodicityType();
        assertEquals(RollingCalendar.PeriodicityType.TOP_OF_DAY, actual);
    }
}
