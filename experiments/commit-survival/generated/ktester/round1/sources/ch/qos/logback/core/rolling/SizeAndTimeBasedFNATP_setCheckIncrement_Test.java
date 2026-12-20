package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_setCheckIncrement_Test {

    /**
     * Instance of the class under test.
     */
    private SizeAndTimeBasedFNATP<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (which delegates to Usage.DIRECT)
        fnatp = new SizeAndTimeBasedFNATP<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        fnatp = null;
    }

    /**
     * Supplies the arguments for {@link #setCheckIncrement_parameterized(java.time.Duration, Duration)}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a {@link java.time.Duration} that will be passed to {@code setCheckIncrement}</li>
     *   <li>the expected {@link ch.qos.logback.core.util.Duration} returned by {@code getCheckIncrement}</li>
     * </ul>
     */
    private static Stream<Arguments> provideCheckIncrementValues() {
        return Stream.of(// Positive normal duration (30 seconds)
        Arguments.of(java.time.Duration.ofSeconds(30), new Duration(java.time.Duration.ofSeconds(30).toMillis())), // Zero duration
        Arguments.of(java.time.Duration.ofMillis(0), new Duration(0L)), // Complex duration: 1 day + 5 hours + 30 minutes
        Arguments.of(java.time.Duration.ofDays(1).plusHours(5).plusMinutes(30), new Duration(java.time.Duration.ofDays(1).plusHours(5).plusMinutes(30).toMillis())), // Null argument – should clear the field
        Arguments.of(null, null), // Negative duration (no validation performed by the method)
        Arguments.of(java.time.Duration.ofSeconds(-10), new Duration(java.time.Duration.ofSeconds(-10).toMillis())));
    }

    @Test
    @DisplayName("setCheckIncrement should store the provided Duration")
    void setCheckIncrement_storesProvidedDuration() {
        // given
        // 5 seconds
        long expectedMillis = 5_000L;
        Duration duration = new Duration(expectedMillis);
        // when
        fnatp.setCheckIncrement(duration);
        // then
        Duration actual = fnatp.getCheckIncrement();
        assertNotNull(actual, "checkIncrement should not be null after setting a value");
        assertEquals(expectedMillis, actual.getMilliseconds(), "The stored Duration should have the same millisecond value as the one set");
    }

    @Test
    @DisplayName("setCheckIncrement should accept null and clear the value")
    void setCheckIncrement_allowsNull() {
        // given
        // set a non‑null value first
        fnatp.setCheckIncrement(new Duration(1234L));
        // when
        fnatp.setCheckIncrement(null);
        // then
        assertNull(fnatp.getCheckIncrement(), "checkIncrement should be null after setting a null value");
    }

    /**
     * Parameterized test that iterates over a collection of {@link java.time.Duration}
     * values (including {@code null}) and checks that {@code setCheckIncrement}
     * stores them unchanged.
     *
     * The {@link java.time.Duration} instances are converted to Logback's
     * {@link ch.qos.logback.core.util.Duration} because the API under test
     * expects the latter.
     */
    @ParameterizedTest(name = "[{index}] setCheckIncrement({0}) → expected {1}")
    @MethodSource("provideCheckIncrementValues")
    @DisplayName("setCheckIncrement should store various Duration values (parameterized)")
    void setCheckIncrement_parameterized(java.time.Duration javaDuration, Duration expectedLogbackDuration) {
        // Convert java.time.Duration → ch.qos.logback.core.util.Duration (if not null)
        Duration toSet = javaDuration == null ? null : new Duration(javaDuration.toMillis());
        // Exercise the method under test
        fnatp.setCheckIncrement(toSet);
        // Verify the internal state via the public getter
        Duration actual = fnatp.getCheckIncrement();
        if (expectedLogbackDuration == null) {
            assertNull(actual, "Expected checkIncrement to be null");
        } else {
            assertNotNull(actual, "Expected a non‑null checkIncrement");
            assertEquals(expectedLogbackDuration.getMilliseconds(), actual.getMilliseconds(), "Stored Duration milliseconds should match the expected value");
        }
    }
}
