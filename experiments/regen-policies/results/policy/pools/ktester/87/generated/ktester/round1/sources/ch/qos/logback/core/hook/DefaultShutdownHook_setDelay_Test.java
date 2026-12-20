package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_setDelay_Test {

    private DefaultShutdownHook shutdownHook;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        shutdownHook = new DefaultShutdownHook();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required)
        shutdownHook = null;
    }

    /**
     * Supplies the arguments for {@link #setDelayUpdatesInternalState(Duration, Duration)}.
     */
    private static Stream<Arguments> provideDelayValues() {
        return Stream.of(// Same instance as DEFAULT_DELAY (0 ms)
        Arguments.of(DefaultShutdownHook.DEFAULT_DELAY, DefaultShutdownHook.DEFAULT_DELAY), // Positive delay: 500 ms
        Arguments.of(Duration.buildByMilliseconds(500), Duration.buildByMilliseconds(500)), // Negative delay: -200 ms (allowed, no validation)
        Arguments.of(Duration.buildByMilliseconds(-200), Duration.buildByMilliseconds(-200)), // Null value – method does not guard against null
        Arguments.of(null, null));
    }

    @Test
    void defaultDelayIsZeroMilliseconds() {
        // given – a newly created DefaultShutdownHook (already set up in @BeforeEach)
        // when – we retrieve its delay
        Duration actual = shutdownHook.getDelay();
        // then – it should be the constant DEFAULT_DELAY (0 ms)
        assertEquals(DefaultShutdownHook.DEFAULT_DELAY, actual, "Default delay should be the constant DEFAULT_DELAY (0 ms)");
    }

    @Test
    void setDelayUpdatesInternalState() {
        // given – a specific non‑zero duration
        // 5 seconds
        Duration newDelay = new Duration(5_000L);
        // when – we set the delay
        shutdownHook.setDelay(newDelay);
        // then – getDelay should return the same instance we set
        Duration actual = shutdownHook.getDelay();
        assertEquals(newDelay, actual, "After calling setDelay, getDelay should return the value that was set");
    }
}