package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import static org.junit.Assert.*;

public class RollingCalendar_computePeriodicityType_2_STest {

    @Test
    public void testComputePeriodicityType() {
        // minute‑level pattern
        RollingCalendar minuteCal = new RollingCalendar("'.'yyyy-MM-dd_HH-mm");
        assertEquals("Pattern with minutes should be TOP_OF_MINUTE",
                RollingCalendar.PeriodicityType.TOP_OF_MINUTE,
                minuteCal.getPeriodicityType());

        // hour‑level pattern
        RollingCalendar hourCal = new RollingCalendar("'.'yyyy-MM-dd_HH");
        assertEquals("Pattern with hours should be TOP_OF_HOUR",
                RollingCalendar.PeriodicityType.TOP_OF_HOUR,
                hourCal.getPeriodicityType());

        // day‑level pattern
        RollingCalendar dayCal = new RollingCalendar("'.'yyyy-MM-dd");
        assertEquals("Pattern with days should be TOP_OF_DAY",
                RollingCalendar.PeriodicityType.TOP_OF_DAY,
                dayCal.getPeriodicityType());

        // week‑level pattern (using week of year)
        RollingCalendar weekCal = new RollingCalendar("'.'yyyy-ww");
        assertEquals("Pattern with weeks should be TOP_OF_WEEK",
                RollingCalendar.PeriodicityType.TOP_OF_WEEK,
                weekCal.getPeriodicityType());

        // month‑level pattern
        RollingCalendar monthCal = new RollingCalendar("'.'yyyy-MM");
        assertEquals("Pattern with months should be TOP_OF_MONTH",
                RollingCalendar.PeriodicityType.TOP_OF_MONTH,
                monthCal.getPeriodicityType());

        // year‑level pattern
        RollingCalendar yearCal = new RollingCalendar("'.'yyyy");
        assertEquals("Pattern with years should be TOP_OF_YEAR",
                RollingCalendar.PeriodicityType.TOP_OF_YEAR,
                yearCal.getPeriodicityType());
    }
}
