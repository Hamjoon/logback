package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange – create a RollingCalendar that rolls over daily at UTC midnight
        // The constructor requires the date pattern, the time‑zone and a locale.
        RollingCalendar rc = new RollingCalendar(
                "'.'yyyy-MM-dd",                 // daily pattern
                TimeZone.getTimeZone("UTC"),    // deterministic time‑zone
                Locale.US);                     // locale (any non‑null value)

        // Input instant: 2023‑03‑15T10:23:45Z (some time during the day)
        Instant input = Instant.parse("2023-03-15T10:23:45Z");
        // Expected next triggering instant: start of the next day (2023‑03‑16T00:00:00Z)
        Instant expected = Instant.parse("2023-03-16T00:00:00Z");

        // Act – RollingCalendar works with java.util.Date, so convert the Instant first
        Date nextDate = rc.getNextTriggeringDate(Date.from(input));
        Instant actual = nextDate.toInstant();

        // Assert
        assertEquals(
                "The next triggering date should be the start of the following UTC day",
                expected,
                actual);
    }
}
