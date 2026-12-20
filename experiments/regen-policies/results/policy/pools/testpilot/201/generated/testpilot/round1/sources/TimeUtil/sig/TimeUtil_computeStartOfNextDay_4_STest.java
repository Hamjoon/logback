package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextDay_4_STest {

    @Test
    public void testComputeStartOfNextDay() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // -----------------------------------------------------------------
            // 1) A typical timestamp during the day
            // -----------------------------------------------------------------
            // 2021‑01‑01T12:34:56.789Z  → epoch millis
            long now = Instant.parse("2021-01-01T12:34:56.789Z").toEpochMilli();

            // Expected start of the next day: 2021‑01‑02T00:00:00.000Z
            long expected = ZonedDateTime.of(2021, 1, 2, 0, 0, 0, 0, ZoneOffset.UTC)
                                         .toInstant()
                                         .toEpochMilli();

            long actual = TimeUtil.computeStartOfNextDay(now);
            assertEquals("Start of next day for a mid‑day timestamp is wrong", expected, actual);

            // -----------------------------------------------------------------
            // 2) Timestamp that is exactly at midnight – should roll to the next day
            // -----------------------------------------------------------------
            long midnightNow = ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)
                                            .toInstant()
                                            .toEpochMilli();

            long expectedFromMidnight = ZonedDateTime.of(2021, 1, 2, 0, 0, 0, 0, ZoneOffset.UTC)
                                                    .toInstant()
                                                    .toEpochMilli();

            long actualFromMidnight = TimeUtil.computeStartOfNextDay(midnightNow);
            assertEquals("Start of next day for a midnight timestamp is wrong",
                         expectedFromMidnight, actualFromMidnight);

            // -----------------------------------------------------------------
            // 3) Cross‑DST transition (if the default zone were not UTC this would matter)
            //    With UTC forced, the result must still be the next calendar day.
            // -----------------------------------------------------------------
            // 2021‑03‑14T01:30:00Z (just before the US DST jump, but irrelevant in UTC)
            long dstNow = Instant.parse("2021-03-14T01:30:00Z").toEpochMilli();
            long expectedDst = ZonedDateTime.of(2021, 3, 15, 0, 0, 0, 0, ZoneOffset.UTC)
                                          .toInstant()
                                          .toEpochMilli();
            assertEquals("Start of next day across a DST boundary is wrong",
                         expectedDst, TimeUtil.computeStartOfNextDay(dstNow));

        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalTz);
        }
    }
}
