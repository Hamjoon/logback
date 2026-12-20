package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

class SizeAndTimeBasedFNATP_setCheckIncrement_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private SizeAndTimeBasedFNATP<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (which delegates to the DIRECT usage mode).
        fnatp = new SizeAndTimeBasedFNATP<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // The class does not hold external resources, but we clear the reference
        // to help the garbage collector in long test suites.
        fnatp = null;
    }

    /**
     * Provides a stream of arguments for the basic functionality tests.
     * Each argument consists of:
     * <ul>
     *   <li>ISO‑8601 duration string (e.g. "PT5S") or "PT0S", "PT-1S", etc.</li>
     *   <li>Human‑readable description (used only for display purposes).</li>
     * </ul>
     */
    private static Stream<Arguments> basicDurationsProvider() {
        return Stream.of(Arguments.of("PT5S", "positive 5 seconds"), Arguments.of("PT0S", "zero duration"), Arguments.of("PT-1S", "negative 1 second"));
    }

    @Test
    @DisplayName("setCheckIncrement stores the provided Duration")
    void setCheckIncrement_storesProvidedDuration() {
        // GIVEN
        // 5 seconds
        Duration expected = new Duration(5_000L);
        // WHEN
        fnatp.setCheckIncrement(expected);
        // THEN
        Duration actual = fnatp.getCheckIncrement();
        assertNotNull(actual, "checkIncrement should not be null after setting a value");
        assertEquals(expected.getMilliseconds(), actual.getMilliseconds(), "The stored Duration should match the one that was set");
    }

    @Test
    @DisplayName("setCheckIncrement accepts null and getCheckIncrement returns null")
    void setCheckIncrement_allowsNull() {
        // GIVEN
        Duration nullDuration = null;
        // WHEN
        fnatp.setCheckIncrement(nullDuration);
        // THEN
        assertNull(fnatp.getCheckIncrement(), "getCheckIncrement should return null when setCheckIncrement is called with null");
    }

    @ParameterizedTest(name = "setCheckIncrement stores {1}")
    @MethodSource("basicDurationsProvider")
    @DisplayName("setCheckIncrement stores various ISO‑8601 durations")
    void setCheckIncrement_storesVariousDurations(String isoDuration, String _description) {
        // GIVEN – convert the ISO‑8601 string to a java.time.Duration,
        // then wrap it into the Logback {@link Duration}.
        java.time.Duration javaDur = java.time.Duration.parse(isoDuration);
        Duration logbackDur = new Duration(javaDur.toMillis());
        // WHEN
        fnatp.setCheckIncrement(logbackDur);
        // THEN – the getter must return a Duration with the same millisecond value.
        Duration actual = fnatp.getCheckIncrement();
        assertNotNull(actual, "checkIncrement should not be null after setting a value");
        assertEquals(logbackDur.getMilliseconds(), actual.getMilliseconds(), "Stored Duration should match the value that was set");
    }

    @Test
    @DisplayName("setCheckIncrement override: second call overwrites the first")
    void setCheckIncrement_overrideBehavior() {
        // GIVEN – first value (1 second)
        Duration first = new Duration(java.time.Duration.ofSeconds(1).toMillis());
        // second value (2 seconds)
        Duration second = new Duration(java.time.Duration.ofSeconds(2).toMillis());
        // WHEN – set twice
        fnatp.setCheckIncrement(first);
        fnatp.setCheckIncrement(second);
        // THEN – getter must reflect the latest value
        Duration actual = fnatp.getCheckIncrement();
        assertNotNull(actual);
        assertEquals(second.getMilliseconds(), actual.getMilliseconds(), "The second setCheckIncrement call should overwrite the first");
    }

    @Test
    @DisplayName("setCheckIncrement accepts an extremely large duration (1000 days)")
    void setCheckIncrement_extremelyLargeDuration() {
        // GIVEN – 1000 days expressed as milliseconds
        java.time.Duration javaDur = java.time.Duration.ofDays(1000);
        Duration large = new Duration(javaDur.toMillis());
        // WHEN
        fnatp.setCheckIncrement(large);
        // THEN
        Duration actual = fnatp.getCheckIncrement();
        assertNotNull(actual);
        assertEquals(large.getMilliseconds(), actual.getMilliseconds(), "Large duration should be stored unchanged");
    }

    @Test
    @DisplayName("setCheckIncrement handles sub‑second precision (123 ms)")
    void setCheckIncrement_subSecondPrecision() {
        // GIVEN – 123 milliseconds = PT0.123S
        java.time.Duration javaDur = java.time.Duration.ofMillis(123);
        Duration subSecond = new Duration(javaDur.toMillis());
        // WHEN
        fnatp.setCheckIncrement(subSecond);
        // THEN
        Duration actual = fnatp.getCheckIncrement();
        assertNotNull(actual);
        assertEquals(123L, actual.getMilliseconds(), "Sub‑second duration should retain exact millisecond precision");
    }

    @Test
    @DisplayName("setCheckIncrement returns the exact same Duration instance")
    void setCheckIncrement_objectIdentity() {
        // GIVEN – a custom Duration instance
        // arbitrary value
        Duration custom = new Duration(7_777L);
        // WHEN
        fnatp.setCheckIncrement(custom);
        // THEN – reference equality must hold
        Duration retrieved = fnatp.getCheckIncrement();
        assertSame(custom, retrieved, "getCheckIncrement should return the same Duration instance that was passed to setCheckIncrement");
    }
}
