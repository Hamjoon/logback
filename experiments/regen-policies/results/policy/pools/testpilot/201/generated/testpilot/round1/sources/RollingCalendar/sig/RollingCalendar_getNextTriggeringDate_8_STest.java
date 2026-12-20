package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.time.Instant;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Create a RollingCalendar that rolls on an hourly basis
            RollingCalendar rc = new RollingCalendar();
            rc.setContext(new ContextAwareBase()); // required for internal logging
            rc.setDatePattern("yyyy-MM-dd_HH");    // hourly pattern

            // 1️⃣ Instant that is *not* on an hour boundary – expect the next hour start
            Instant instant = Instant.parse("2023-01-01T10:15:30Z");
            Instant expected = Instant.parse("2023-01-01T11:00:00Z");
            Instant actual = rc.getNextTriggeringDate(instant);
            assertEquals("Next triggering date should be the start of the next hour", expected, actual);

            // 2️⃣ Instant that is exactly on an hour boundary – expect the *following* hour
            Instant onBoundary = Instant.parse("2023-01-01T11:00:00Z");
            Instant expectedNext = Instant.parse("2023-01-01T12:00:00Z");
            Instant actualNext = rc.getNextTriggeringDate(onBoundary);
            assertEquals("When on an exact boundary, the next trigger should be the following hour", expectedNext, actualNext);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
