package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_SBTest {

    @Test
    public void testGetNextTriggeringDate() {
        // Use UTC to make the test deterministic regardless of the host timezone
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // RollingCalendar expects a ContextAwareBase and a date pattern.
        // The pattern "yyyy-MM-dd" corresponds to a daily rolling period.
        RollingCalendar rc = new RollingCalendar(new ContextAwareBase(), "yyyy-MM-dd");
        rc.setTimeZone(utc);

        // 1️⃣  A time that is *inside* a day – the next trigger should be the start of the following day.
        Instant insideDay = Instant.parse("2023-01-01T10:15:30Z");
        Instant expectedNextDay = Instant.parse("2023-01-02T00:00:00Z");
        Instant actualNextDay = rc.getNextTriggeringDate(insideDay);
        assertEquals("Next triggering date for a time inside the day should be start of next day",
                expectedNextDay, actualNextDay);

        // 2️⃣  A time that is exactly on the boundary – the next trigger should still be the start of the *next* day.
        Instant onBoundary = Instant.parse("2023-01-01T00:00:00Z");
        Instant expectedAfterBoundary = Instant.parse("2023-01-02T00:00:00Z");
        Instant actualAfterBoundary = rc.getNextTriggeringDate(onBoundary);
        assertEquals("Next triggering date for a time on the boundary should be start of next day",
                expectedAfterBoundary, actualAfterBoundary);
    }
}
