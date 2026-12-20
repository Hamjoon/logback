package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_STest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Use a daily pattern and UTC to make the expected Instants easy to reason about
        // The RollingCalendar constructor expects the TimeZone before the Locale.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);

        // Base instant: 2023‑01‑01 10:15:30 UTC
        Instant base = Instant.parse("2023-01-01T10:15:30Z");

        // 1 period ahead (next day) should be midnight of 2023‑01‑02 UTC
        Instant expectedNextDay = Instant.parse("2023-01-02T00:00:00Z");
        Instant actualNextDay = rc.getEndOfNextNthPeriod(base, 1);
        assertEquals("End of next 1 daily period is incorrect", expectedNextDay, actualNextDay);

        // 2 periods ahead (day after next) should be midnight of 2023‑01‑03 UTC
        Instant expectedDayAfterNext = Instant.parse("2023-01-03T00:00:00Z");
        Instant actualDayAfterNext = rc.getEndOfNextNthPeriod(base, 2);
        assertEquals("End of next 2 daily periods is incorrect", expectedDayAfterNext, actualDayAfterNext);
    }
}
