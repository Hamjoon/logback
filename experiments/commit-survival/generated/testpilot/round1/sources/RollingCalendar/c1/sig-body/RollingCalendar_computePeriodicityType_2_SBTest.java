package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class RollingCalendar_computePeriodicityType_2_SBTest {

    @Test
    public void testComputePeriodicityType() {
        RollingCalendar rc = new RollingCalendar();
        rc.setContext(new ContextBase());

        Object[][] cases = {
                // pattern                     expected periodicity type
                {"yyyy-MM-dd_HH-mm", PeriodicityType.TOP_OF_MINUTE},
                {"yyyy-MM-dd_HH",    PeriodicityType.TOP_OF_HOUR},
                {"yyyy-MM-dd",       PeriodicityType.TOP_OF_DAY},
                {"yyyy-ww",          PeriodicityType.TOP_OF_WEEK},
                {"yyyy-MM",          PeriodicityType.TOP_OF_MONTH},
                {"yyyy",             PeriodicityType.ERRONEOUS}
        };

        for (Object[] c : cases) {
            String pattern = (String) c[0];
            PeriodicityType expected = (PeriodicityType) c[1];

            rc.setDatePattern(pattern);
            PeriodicityType actual = rc.computePeriodicityType();

            assertEquals("Pattern \"" + pattern + "\" should yield " + expected, expected, actual);
        }
    }
}
