package ch.qos.logback.core.rolling.helper;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.RollingCalendar.PeriodicityType;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingCalendar#getPeriodicityType()}.
 *
 * The test creates {@link RollingCalendar} instances with known date patterns and
 * verifies that the inferred {@link PeriodicityType} matches the expected value.
 */
public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // Mock a ContextAwareBase – RollingCalendar only uses it for logging.
        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);

        // DAILY pattern (e.g., "'.'yyyy-MM-dd")
        RollingCalendar dailyCalendar = new RollingCalendar(mockContext, "'.'yyyy-MM-dd");
        PeriodicityType dailyType = dailyCalendar.getPeriodicityType();
        assertEquals("Pattern with year-month-day should be DAILY",
                PeriodicityType.DAILY, dailyType);

        // HOURLY pattern (e.g., "'.'yyyy-MM-dd_HH")
        RollingCalendar hourlyCalendar = new RollingCalendar(mockContext, "'.'yyyy-MM-dd_HH");
        PeriodicityType hourlyType = hourlyCalendar.getPeriodicityType();
        assertEquals("Pattern with year-month-day-hour should be HOURLY",
                PeriodicityType.HOURLY, hourlyType);

        // MINUTELY pattern (e.g., "'.'yyyy-MM-dd_HH-mm")
        RollingCalendar minutelyCalendar = new RollingCalendar(mockContext, "'.'yyyy-MM-dd_HH-mm");
        PeriodicityType minutelyType = minutelyCalendar.getPeriodicityType();
        assertEquals("Pattern with year-month-day-hour-minute should be MINUTELY",
                PeriodicityType.MINUTELY, minutelyType);
    }
}
