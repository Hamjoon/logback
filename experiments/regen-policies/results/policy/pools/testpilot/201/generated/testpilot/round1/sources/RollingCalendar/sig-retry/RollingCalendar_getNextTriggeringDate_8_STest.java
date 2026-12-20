package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // RollingCalendar that rolls on an hourly basis.
            // The constructor takes the date pattern directly – no need for a separate setter.
            RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");

            // 1️⃣ Instant that is *not* on an hour boundary – expect the next hour start
            Instant instant = Instant.parse("2023-01-01T10:15:30Z");
            Instant expected = Instant.parse("2023-01-01T11:00:00Z");
            Date actualDate = rc.getNextTriggeringDate(Date.from(instant));
            Instant actual = actualDate.toInstant();
            assertEquals("Next triggering date should be the start of the next hour", expected, actual);

            // 2️⃣ Instant that is exactly on an hour boundary – expect the *following* hour
            Instant onBoundary = Instant.parse("2023-01-01T11:00:00Z");
            Instant expectedNext = Instant.parse("2023-01-01T12:00:00Z");
            Date actualNextDate = rc.getNextTriggeringDate(Date.from(onBoundary));
            Instant actualNext = actualNextDate.toInstant();
            assertEquals("When on an exact boundary, the next trigger should be the following hour",
                         expectedNext, actualNext);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
