package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#getPeriodicityType()}.
 */
public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // A date pattern that should resolve to a daily rollover.
        String dailyPattern = "yyyy-MM-dd";
        RollingCalendar rc = new RollingCalendar(dailyPattern, TimeZone.getDefault());

        RollingCalendar.PeriodicityType actual = rc.getPeriodicityType();

        assertEquals("The periodicity type for a daily pattern must be TOP_OF_DAY",
                RollingCalendar.PeriodicityType.TOP_OF_DAY, actual);
    }
}
