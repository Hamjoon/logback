package ch.qos.logback.core.util;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextWeek_Test {

    /**
     * Keep a copy of the original default locale & time‑zone so we can restore them.
     */
    private static Locale originalLocale;

    private static TimeZone originalTimeZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve original settings
        originalLocale = Locale.getDefault();
        originalTimeZone = TimeZone.getDefault();
        // For deterministic results we force UTC and a Sunday‑first locale (US).
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with the same locale (US) – defensive reset.
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the JVM defaults so other tests are not affected.
        TimeZone.setDefault(originalTimeZone);
        Locale.setDefault(originalLocale);
    }

    /**
     * Helper that converts a GMT‑based timestamp to the current default
     * time‑zone used by the JVM. This reproduces the behaviour of the
     * original {@code TimeUtilTest.correctBasedOnTimeZone} method.
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Calculates the extra day offset that appears in the original test
     * when the locale's first day of week differs from {@link Calendar#SUNDAY}.
     * This method reproduces the same logic so that the delta assertion
     * stays in sync with the original test expectations.
     */
    private int weekDayOffset() {
        Calendar cal = Calendar.getInstance();
        int dayOffset = cal.getFirstDayOfWeek() - Calendar.SUNDAY;
        return dayOffset != 0 ? dayOffset : 0;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * @return a stream of {@link Arguments} containing (now, expected, description)
     */
    private static Stream<Arguments> provideComputeStartOfNextWeekCases() {
        return Stream.of(// Typical mid‑week date (2023‑03‑15 10:30:45 UTC)
        // Expected start of *next* week = Sunday 2023‑03‑19 00:00:00 UTC
        Arguments.of(1678962645000L, 1679184000000L, "Typical mid‑week date – next week start should be Sunday 2023‑03‑19 00:00:00 UTC"), // Input is exactly the start of a week (Sunday 2023‑03‑12 00:00:00 UTC)
        // Next week start = Sunday 2023‑03‑19 00:00:00 UTC
        Arguments.of(1678665600000L, 1679184000000L, "Exact week start – next week start should be Sunday 2023‑03‑19 00:00:00 UTC"), // Very end of a year (2022‑12‑31 23:59:59 UTC)
        // Next week start = Sunday 2023‑01‑01 00:00:00 UTC
        Arguments.of(1672531199000L, 1672531200000L, "End‑of‑year rollover – next week start should be Sunday 2023‑01‑01 00:00:00 UTC"), // Leap‑year case (Saturday 2020‑02‑29 12:00:00 UTC)
        // With US locale (first day = Sunday) the next week starts on Sunday 2020‑03‑01.
        Arguments.of(1582939200000L, 1583020800000L, "Leap‑year Saturday with Sunday‑first locale – next week start Sunday 2020‑03‑01 00:00:00 UTC"), // Epoch start (1970‑01‑01 00:00:00 UTC)
        // Next week start = Sunday 1970‑01‑04 00:00:00 UTC
        Arguments.of(0L, 259200000L, "Epoch start – next week start should be Sunday 1970‑01‑04 00:00:00 UTC"), // One day before the epoch (1969‑12‑31 00:00:00 UTC)
        // Next week start should still be Sunday 1970‑01‑04 00:00:00 UTC
        Arguments.of(-86400000L, 259200000L, "One day before epoch – next week start should still be Sunday 1970‑01‑04 00:00:00 UTC"), // Monday 2021‑01‑04 10:00:00 UTC (default US locale, Sunday‑first)
        // Next week start = Sunday 2021‑01‑10 00:00:00 UTC
        Arguments.of(1610286000000L, 1610841600000L, "Monday with default Sunday‑first locale – next week start Sunday 2021‑01‑10 00:00:00 UTC"), // Just before the week boundary (Saturday 2021‑08‑07 23:59:59 UTC)
        // Rolls to Sunday 2021‑08‑08 00:00:00 UTC
        Arguments.of(1628380799000L, 1628380800000L, "Just before week boundary – rolls to Sunday 2021‑08‑08 00:00:00 UTC"), // Late‑year Monday (2020‑12‑28 13:00:00 UTC) with default US locale
        // Next week start = Sunday 2021‑01‑03 00:00:00 UTC
        Arguments.of(1609167600000L, 1609632000000L, "Late‑year Monday with default Sunday‑first locale – next week start Sunday 2021‑01‑03 00:00:00 UTC"));
    }

    @Test
    void testComputeStartOfNextWeek() {
        // ------------------------------------------------------------
        // GIVEN
        // ------------------------------------------------------------
        // Original timestamp (GMT) for Mon Nov 20 18:05:17 GMT 2006
        long nowGmt = 1164045917522L;
        long now = correctBasedOnTimeZone(nowGmt);
        // ------------------------------------------------------------
        // WHEN – compute the expected value using the same algorithm
        // ------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTime().getTime();
        // ------------------------------------------------------------
        // AND – invoke the method under test
        // ------------------------------------------------------------
        long computed = TimeUtil.computeStartOfNextWeek(now);
        // ------------------------------------------------------------
        // THEN – verify both the absolute value and the delta
        // ------------------------------------------------------------
        assertEquals(expected - now, 1000L * (3600L * (5 + 24L * (5 + weekDayOffset())) + 60L * 54 + 42) + 478, "Delta between now and the start of next week does not match the expected calculation");
        assertEquals(expected, computed, "Computed start of next week does not match the expected timestamp");
    }

    /**
     * Parameterised test that validates {@link TimeUtil#computeStartOfNextWeek(long)}
     * against a comprehensive set of timestamps.
     *
     * @param now         the input timestamp (milliseconds since epoch, UTC)
     * @param expected    the expected start‑of‑next‑week timestamp (UTC)
     * @param description a short description of the scenario (used as test name)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextWeekCases")
    void testComputeStartOfNextWeekParameterized(long now, long expected, String description) {
        // Act
        long actual = TimeUtil.computeStartOfNextWeek(now);
        // Assert
        assertEquals(expected, actual, () -> "Failed for case: " + description + " (now=" + now + ")");
    }
}
