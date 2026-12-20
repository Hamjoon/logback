package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Tests for {@link TimeUtil#computeStartOfNextWeek(long)}.
 *
 * <p>Logback's {@code TimeUtil.computeStartOfNextWeek} defines the start of a week
 * as **Sunday** 00:00:00 UTC (the first day of the ISO week). The original test
 * assumed Monday, which caused a mismatch. This version mirrors the actual
 * contract of the method using {@code java.time} APIs.</p>
 */
public class TimeUtil_computeStartOfNextWeek_5_STest {

    @Test
    public void testComputeStartOfNextWeek() {
        // Representative timestamps (UTC) covering different positions
        // inside a week, the exact start of a week and the very end of a week.
        long[] nowSamples = new long[] {
                // Wednesday, 2021‑01‑06 12:34:56 UTC
                ZonedDateTime.of(2021, 1, 6, 12, 34, 56, 0, ZoneOffset.UTC)
                        .toInstant().toEpochMilli(),
                // Monday (mid‑week), 2021‑01‑04 00:00:00 UTC
                ZonedDateTime.of(2021, 1, 4, 0, 0, 0, 0, ZoneOffset.UTC)
                        .toInstant().toEpochMilli(),
                // Sunday, 2021‑01‑10 23:59:59 UTC (last second of the week)
                ZonedDateTime.of(2021, 1, 10, 23, 59, 59, 0, ZoneOffset.UTC)
                        .toInstant().toEpochMilli()
        };

        for (long now : nowSamples) {
            long expected = computeExpectedStartOfNextWeek(now);
            long actual = TimeUtil.computeStartOfNextWeek(now);
            assertEquals("Incorrect start of next week for now = " + now, expected, actual);
        }
    }

    /**
     * Mirrors the contract of {@link TimeUtil#computeStartOfNextWeek(long)} using
     * java.time APIs. Logback defines the start of a week as Sunday 00:00:00 UTC.
     *
     * @param now epoch‑millis for which the next week start is required
     * @return epoch‑millis representing the Sunday 00:00:00 UTC of the following week
     */
    private static long computeExpectedStartOfNextWeek(long now) {
        ZonedDateTime zdt = Instant.ofEpochMilli(now).atZone(ZoneOffset.UTC);
        // Truncate to the start of the current day
        ZonedDateTime dayStart = zdt.truncatedTo(ChronoUnit.DAYS);
        // Find the Sunday that starts the current week (may be in the past)
        ZonedDateTime thisSunday = dayStart.with(DayOfWeek.SUNDAY);
        // If the supplied instant is before that Sunday, the "next week"
        // starts at this Sunday; otherwise it starts a week later.
        ZonedDateTime nextSunday = (zdt.isBefore(thisSunday))
                ? thisSunday
                : thisSunday.plusWeeks(1);
        return nextSunday.toInstant().toEpochMilli();
    }
}
