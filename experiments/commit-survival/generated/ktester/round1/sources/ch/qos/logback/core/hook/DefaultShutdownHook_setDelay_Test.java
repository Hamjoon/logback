package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_setDelay_Test {

    /**
     * Instance of the class under test.
     */
    private DefaultShutdownHook shutdownHook;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        shutdownHook = new DefaultShutdownHook();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        shutdownHook = null;
    }

    private static Stream<Arguments> stateMutationProvider() {
        return Stream.of(// Positive delay
        Arguments.of(Duration.buildByMilliseconds(1500L), Duration.buildByMilliseconds(1500L), "Positive delay should be stored unchanged"), // Explicit default constant
        Arguments.of(DefaultShutdownHook.DEFAULT_DELAY, DefaultShutdownHook.DEFAULT_DELAY, "Setting the constant DEFAULT_DELAY must retain the same instance"), // Null handling (already covered by a dedicated test, but kept for completeness)
        Arguments.of(null, null, "Null delay should be stored as null"));
    }

    @Test
    @DisplayName("setDelay should store the provided Duration")
    void setDelayStoresProvidedDuration() {
        // given
        Duration customDelay = Duration.buildByMilliseconds(1234L);
        // when
        shutdownHook.setDelay(customDelay);
        // then
        assertSame(customDelay, shutdownHook.getDelay(), "The delay stored by setDelay must be exactly the instance supplied");
    }

    @Test
    @DisplayName("Default delay is ZERO milliseconds")
    void defaultDelayIsZero() {
        // given – a freshly constructed hook (already created in @BeforeEach)
        // when
        Duration delay = shutdownHook.getDelay();
        // then
        assertEquals(DefaultShutdownHook.DEFAULT_DELAY, delay, "A newly created DefaultShutdownHook must have the default delay");
    }

    @Test
    @DisplayName("setDelay accepts null without throwing (behavior defined by implementation)")
    void setDelayAcceptsNull() {
        // given
        // (null is a valid argument for this simple setter – the class does not guard against it)
        // when / then
        assertDoesNotThrow(() -> shutdownHook.setDelay(null), "Calling setDelay with null should not throw an exception");
        assertNull(shutdownHook.getDelay(), "After setting a null delay, getDelay should return null");
    }

    @ParameterizedTest(name = "{index} => delay={0}")
    @MethodSource("stateMutationProvider")
    @DisplayName("State‑mutation tests for setDelay")
    void stateMutationTests(Duration inputDelay, Duration expectedDelay, String description) {
        // given
        // (inputDelay may be null)
        // when
        shutdownHook.setDelay(inputDelay);
        // then
        assertEquals(expectedDelay, shutdownHook.getDelay(), description);
    }

    @Test
    @DisplayName("setDelay accepts a negative Duration")
    void setDelayAcceptsNegativeDuration() {
        // given
        Duration negative = Duration.buildByMilliseconds(-100L);
        // when
        shutdownHook.setDelay(negative);
        // then
        assertEquals(negative, shutdownHook.getDelay(), "Negative duration should be stored without validation");
    }

    @Test
    @DisplayName("setDelay accepts Long.MAX_VALUE milliseconds")
    void setDelayAcceptsMaxLongDuration() {
        // given
        Duration max = Duration.buildByMilliseconds(Long.MAX_VALUE);
        // when
        shutdownHook.setDelay(max);
        // then
        assertEquals(max, shutdownHook.getDelay(), "Maximum long value should be stored correctly");
    }

    @Test
    @DisplayName("Successive setDelay calls overwrite previous value")
    void successiveSetDelayCallsOverwrite() {
        // given
        Duration first = Duration.buildByMilliseconds(500L);
        Duration second = Duration.buildByMilliseconds(2000L);
        // when
        shutdownHook.setDelay(first);
        shutdownHook.setDelay(second);
        // then
        assertEquals(second, shutdownHook.getDelay(), "The second call must replace the first delay value");
    }

    @Test
    @DisplayName("Zero‑millisecond Duration distinct from DEFAULT_DELAY")
    void zeroDelayDistinctInstance() {
        // given
        // not the constant
        Duration zeroDistinct = Duration.buildByMilliseconds(0L);
        // when
        shutdownHook.setDelay(zeroDistinct);
        // then
        assertEquals(0L, shutdownHook.getDelay().getMilliseconds(), "Stored duration must represent zero milliseconds");
        assertNotSame(DefaultShutdownHook.DEFAULT_DELAY, shutdownHook.getDelay(), "Instance should not be the same as DEFAULT_DELAY constant");
    }

    @Test
    @DisplayName("setDelay stores a Duration built by seconds")
    void setDelayWithSecondsFactory() {
        // given
        Duration twoSeconds = Duration.buildBySeconds(2L);
        // when
        shutdownHook.setDelay(twoSeconds);
        // then
        assertEquals(twoSeconds, shutdownHook.getDelay(), "Duration built via seconds factory should be stored unchanged");
    }
}