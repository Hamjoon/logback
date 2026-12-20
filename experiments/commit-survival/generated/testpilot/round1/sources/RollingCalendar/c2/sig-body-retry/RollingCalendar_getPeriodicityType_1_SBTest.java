package ch.qos.logback.core.rolling.helper;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link RollingCalendar#getPeriodicityType()}.
 *
 * The test creates {@link RollingCalendar} instances with known date patterns and
 * verifies that the inferred {@link PeriodicityType} matches the expected value.
 */
public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // DAILY pattern (e.g., "'.'yyyy-MM-dd")
        RollingCalendar dailyCalendar = new RollingCalendar("'.'yyyy-MM-dd");
        PeriodicityType dailyType = dailyCalendar.getPeriodicityType();
        assertEquals("Pattern with year-month-day should be TOP_OF_DAY",
                PeriodicityType.TOP_OF_DAY, dailyType);

        // HOURLY pattern (e.g., "'.'yyyy-MM-dd_HH")
        RollingCalendar hourlyCalendar = new RollingCalendar("'.'yyyy-MM-dd_HH");
        PeriodicityType hourlyType = hourlyCalendar.getPeriodicityType();
        assertEquals("Pattern with year-month-day-hour should be TOP_OF_HOUR",
                PeriodicityType.TOP_OF_HOUR, hourlyType);

        // MINUTELY pattern (e.g., "'.'yyyy-MM-dd_HH-mm")
        RollingCalendar minutelyCalendar = new RollingCalendar("'.'yyyy-MM-dd_HH-mm");
        PeriodicityType minutelyType = minutelyCalendar.getPeriodicityType();
        assertEquals("Pattern with year-month-day-hour-minute should be TOP_OF_MINUTE",
                PeriodicityType.TOP_OF_MINUTE, minutelyType);
    }
}
