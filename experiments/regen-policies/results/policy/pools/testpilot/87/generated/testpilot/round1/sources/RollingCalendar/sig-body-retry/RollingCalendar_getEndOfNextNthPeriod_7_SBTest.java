package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link RollingCalendar#getEndOfNextNthPeriod(java.time.Instant, int)}.
 *
 * The original test used a non‑existent constructor of {@code RollingCalendar}
 * that required a {@code ContextAwareBase}.  The actual API provides only
 * constructors that accept a date pattern (and optionally a {@code TimeZone}
 * and {@code Locale}).  This version uses the correct constructor and keeps
 * the deterministic UTC time‑zone handling.
 */
public class RollingCalendar_getEndOfNextNthPeriod_7_SBTest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Ensure deterministic timezone handling
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Daily rolling pattern (e.g., ".2023-01-01")
            RollingCalendar rc = new RollingCalendar("'.'yyyy-MM-dd");

            Instant baseInstant = Instant.parse("2023-01-01T10:15:30Z");

            // 1 period ahead → start of the next day (midnight UTC)
            Instant expectedNextDay = Instant.parse("2023-01-02T00:00:00Z");
            Instant actualNextDay = rc.getEndOfNextNthPeriod(baseInstant, 1);
            assertEquals(expectedNextDay, actualNextDay);

            // 3 periods ahead → start of the fourth day
            Instant expectedThirdDay = Instant.parse("2023-01-04T00:00:00Z");
            Instant actualThirdDay = rc.getEndOfNextNthPeriod(baseInstant, 3);
            assertEquals(expectedThirdDay, actualThirdDay);
        } finally {
            // Restore original timezone
            TimeZone.setDefault(originalTZ);
        }
    }
}
