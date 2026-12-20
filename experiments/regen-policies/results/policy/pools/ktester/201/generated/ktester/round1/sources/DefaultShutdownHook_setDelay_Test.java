package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_setDelay_Test {

    private DefaultShutdownHook shutdownHook;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        shutdownHook = new DefaultShutdownHook();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        shutdownHook = null;
    }

    private static Stream<Arguments> positiveDelayProvider() {
        return Stream.of(Arguments.of(Duration.buildByMilliseconds(250L)), Arguments.of(Duration.buildByMilliseconds(1_000_000L)));
    }

    private static Stream<Arguments> negativeDelayProvider() {
        return Stream.of(Arguments.of(Duration.buildByMilliseconds(-100L)));
    }

    @Test
    @DisplayName("Default delay should be DEFAULT_DELAY")
    void defaultDelay_isDefaultDelay() {
        // given
        Duration expected = DefaultShutdownHook.DEFAULT_DELAY;
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(expected, actual, "The default delay of a newly constructed DefaultShutdownHook should be DEFAULT_DELAY");
    }

    @Test
    @DisplayName("setDelay should update the internal delay")
    void setDelay_updatesDelay() {
        // given
        // 1.5 seconds
        Duration newDelay = Duration.buildByMilliseconds(1500L);
        // when
        shutdownHook.setDelay(newDelay);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(newDelay, result, "After calling setDelay, getDelay should return the value that was set");
    }

    @Test
    @DisplayName("setDelay should accept zero duration")
    void setDelay_acceptsZeroDuration() {
        // given
        Duration zero = Duration.buildByMilliseconds(0L);
        // when
        shutdownHook.setDelay(zero);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(zero, result, "Zero duration should be accepted and returned by getDelay");
    }

    @Test
    @DisplayName("setDelay should accept negative duration (edge case)")
    void setDelay_acceptsNegativeDuration() {
        // given
        Duration negative = Duration.buildByMilliseconds(-100L);
        // when
        shutdownHook.setDelay(negative);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(negative, result, "Negative duration should be stored as‑is; the class does not enforce positivity");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setDelay with positive duration {0}")
    @MethodSource("positiveDelayProvider")
    @DisplayName("setDelay should store positive durations correctly")
    void setDelayPositive_updatesDelay(Duration inputDelay) {
        // when
        shutdownHook.setDelay(inputDelay);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(inputDelay, result, "After setting a positive delay, getDelay should return the same Duration");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("setDelay should accept explicit zero duration")
    void setDelayZeroExplicit_acceptsZero() {
        // given
        Duration zero = Duration.buildByMilliseconds(0L);
        // when
        shutdownHook.setDelay(zero);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(zero, result, "Explicitly setting the delay to zero should be stored and returned unchanged");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setDelay with negative duration {0}")
    @MethodSource("negativeDelayProvider")
    @DisplayName("setDelay should store negative durations as‑is")
    void setDelayNegative_acceptsNegative(Duration negativeDelay) {
        // when
        shutdownHook.setDelay(negativeDelay);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(negativeDelay, result, "Negative durations should be stored unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("setDelay should throw NullPointerException when passed null")
    void setDelayNull_throwsNPE() {
        // given
        Duration nullDelay = null;
        // when
        Executable call = () -> shutdownHook.setDelay(nullDelay);
        // then
        assertThrows(NullPointerException.class, call, "Passing null to setDelay is expected to throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("setDelay called multiple times should keep the last value")
    void setDelayMultipleCalls_overwritesPrevious() {
        // given
        Duration first = Duration.buildByMilliseconds(500L);
        Duration second = Duration.buildByMilliseconds(1500L);
        // when
        shutdownHook.setDelay(first);
        shutdownHook.setDelay(second);
        Duration result = shutdownHook.getDelay();
        // then
        assertEquals(second, result, "The last call to setDelay should overwrite any previous value");
    }
}
