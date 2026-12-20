package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TimeZone;
import java.util.Locale;

/**
 * Tests for {@link RollingCalendar#getPeriodicityType()}.
 */
public class RollingCalendar_getPeriodicityType_1_SBTest {

    @Test
    public void testGetPeriodicityType() {
        // A date pattern that should resolve to a daily rollover.
        String dailyPattern = "yyyy-MM-dd";

        // Use the constructor that matches the available API.
        RollingCalendar rc = new RollingCalendar(dailyPattern,
                                                TimeZone.getDefault(),
                                                Locale.getDefault());

        // The method exists, but the exact return type may be a private enum.
        // Compare using its string representation.
        Object actual = rc.getPeriodicityType();

        assertEquals("The periodicity type for a daily pattern must be TOP_OF_DAY",
                     "TOP_OF_DAY",
                     actual.toString());
    }
}
