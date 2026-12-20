package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_SBTest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange: create a RollingCalendar that rolls daily and force UTC to avoid
        // platform‑dependent timezone issues.
        // The RollingCalendar constructor requires a date pattern (and optionally a
        // TimeZone and Locale). We use the constructor that only takes the pattern.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));   // explicit UTC
        rc.setLocale(Locale.US);                       // ensure a deterministic locale

        // An arbitrary instant during the day 2023‑01‑01.
        Date input = Date.from(Instant.parse("2023-01-01T10:15:30Z"));

        // Act: compute the next triggering date.
        Date actualNext = rc.getNextTriggeringDate(input);

        // The expected next triggering instant is the start of the next day (midnight UTC).
        Date expectedNext = Date.from(Instant.parse("2023-01-02T00:00:00Z"));

        // Assert: the method returns the correct next triggering instant.
        assertEquals("The next triggering date should be the start of the following day in UTC",
                expectedNext, actualNext);
    }
}
