package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Duration_buildByDays_Test{

    /** Coefficient used by {@link Duration} to convert days to milliseconds. */
    private static final long DAYS_COEFFICIENT = 24L * 60L * 60L * 1000L; // 86_400_000

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void buildByDays_withWholeNumber_returnsExactMilliseconds() {
        // given
        double days = 3.0;

        // when
        Duration duration = Duration.buildByDays(days);

        // then
        long expected = (long) (DAYS_COEFFICIENT * days);
        assertEquals(expected, duration.getMilliseconds(),
                "Duration built from whole number of days should match the coefficient multiplication");
    }

    @Test
    void buildByDays_withFractionalValue_truncatesTowardsZero() {
        // given
        double days = 2.75; // 2 days + 0.75 day

        // when
        Duration duration = Duration.buildByDays(days);

        // then
        long expected = (long) (DAYS_COEFFICIENT * days); // cast truncates fractional part of milliseconds
        assertEquals(expected, duration.getMilliseconds(),
                "Fractional days should be converted to milliseconds and truncated to long");
    }

    @Test
    void buildByDays_withZero_returnsZeroMilliseconds() {
        // given
        double days = 0.0;

        // when
        Duration duration = Duration.buildByDays(days);

        // then
        assertEquals(0L, duration.getMilliseconds(),
                "Zero days must result in zero milliseconds");
    }

    @Test
    void buildByDays_withNegativeValue_returnsNegativeMilliseconds() {
        // given
        double days = -1.5;

        // when
        Duration duration = Duration.buildByDays(days);

        // then
        long expected = (long) (DAYS_COEFFICIENT * days);
        assertEquals(expected, duration.getMilliseconds(),
                "Negative days should produce a negative millisecond value");
    }

    @Test
    void buildByDays_consistencyWithValueOf() {
        // given
        double days = 4.2;
        String durationString = days + " day";

        // when
        Duration viaBuild = Duration.buildByDays(days);
        Duration viaValueOf = Duration.valueOf(durationString);

        // then
        assertEquals(viaBuild.getMilliseconds(), viaValueOf.getMilliseconds(),
                "buildByDays should produce the same result as valueOf for the same day value");
    }
}