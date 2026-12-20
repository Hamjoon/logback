package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        // minute‑level pattern
        RollingCalendar minuteCal = new RollingCalendar();
        minuteCal.setDatePattern("'.'yyyy-MM-dd_HH-mm");
        assertEquals("Pattern with minutes should be TOP_OF_MINUTE",
                PeriodicityType.TOP_OF_MINUTE, minuteCal.computePeriodicityType());

        // hour‑level pattern
        RollingCalendar hourCal = new RollingCalendar();
        hourCal.setDatePattern("'.'yyyy-MM-dd_HH");
        assertEquals("Pattern with hours should be TOP_OF_HOUR",
                PeriodicityType.TOP_OF_HOUR, hourCal.computePeriodicityType());

        // day‑level pattern
        RollingCalendar dayCal = new RollingCalendar();
        dayCal.setDatePattern("'.'yyyy-MM-dd");
        assertEquals("Pattern with days should be TOP_OF_DAY",
                PeriodicityType.TOP_OF_DAY, dayCal.computePeriodicityType());

        // week‑level pattern (using week of year)
        RollingCalendar weekCal = new RollingCalendar();
        weekCal.setDatePattern("'.'yyyy-ww");
        assertEquals("Pattern with weeks should be TOP_OF_WEEK",
                PeriodicityType.TOP_OF_WEEK, weekCal.computePeriodicityType());

        // month‑level pattern
        RollingCalendar monthCal = new RollingCalendar();
        monthCal.setDatePattern("'.'yyyy-MM");
        assertEquals("Pattern with months should be TOP_OF_MONTH",
                PeriodicityType.TOP_OF_MONTH, monthCal.computePeriodicityType());

        // year‑level pattern
        RollingCalendar yearCal = new RollingCalendar();
        yearCal.setDatePattern("'.'yyyy");
        assertEquals("Pattern with years should be TOP_OF_YEAR",
                PeriodicityType.TOP_OF_YEAR, yearCal.computePeriodicityType());
    }
}
