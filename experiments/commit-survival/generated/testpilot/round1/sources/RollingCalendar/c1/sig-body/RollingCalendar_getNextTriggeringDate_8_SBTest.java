package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_SBTest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange: create a RollingCalendar that rolls daily and force UTC to avoid
        // platform‑dependent timezone issues.
        RollingCalendar rc = new RollingCalendar();
        rc.setDatePattern("yyyy-MM-dd");               // daily rolling
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));   // explicit UTC

        // An arbitrary instant during the day 2023‑01‑01.
        Instant input = Instant.parse("2023-01-01T10:15:30Z");

        // Act: compute the next triggering date.
        Instant actualNext = rc.getNextTriggeringDate(input);

        // The expected next triggering instant is the start of the next day (midnight UTC).
        Instant expectedNext = Instant.parse("2023-01-02T00:00:00Z");

        // Assert: the method returns the correct next triggering instant.
        assertEquals("The next triggering date should be the start of the following day in UTC",
                expectedNext, actualNext);
    }
}
