package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_getPeriodicityType_1_STest {

    @Test
    public void testGetPeriodicityType() {
        // each entry: {datePattern, expected PeriodicityType}
        Object[][] cases = {
                {"yyyy-MM-dd", RollingCalendar.PeriodicityType.TOP_OF_DAY},
                {"yyyy-MM-dd_HH", RollingCalendar.PeriodicityType.TOP_OF_HOUR},
                {"yyyy-MM-dd_HH-mm", RollingCalendar.PeriodicityType.TOP_OF_MINUTE},
                {"yyyy-ww", RollingCalendar.PeriodicityType.TOP_OF_WEEK},
                {"yyyy-MM", RollingCalendar.PeriodicityType.TOP_OF_MONTH}
        };

        for (Object[] c : cases) {
            String pattern = (String) c[0];
            RollingCalendar.PeriodicityType expected = (RollingCalendar.PeriodicityType) c[1];

            RollingCalendar rc = new RollingCalendar();
            rc.setDatePattern(pattern);               // configure the pattern
            RollingCalendar.PeriodicityType actual = rc.getPeriodicityType();

            assertEquals("Pattern \"" + pattern + "\" should yield " + expected,
                    expected, actual);
        }
    }
}
