package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_getDelay_Test extends ShutdownHookBase {

    private DefaultShutdownHook shutdownHook;

    /**
     * The default delay (0 ms) used when no explicit delay has been configured.
     */
    public static final Duration DEFAULT_DELAY = Duration.buildByMilliseconds(0);

    /**
     * The delay value supplied via {@link #setDelay(Duration)} – may be {@code null}.
     */
    private Duration delay;

    /**
     * Tracks whether {@link #setDelay(Duration)} has been called at least once.
     */
    private boolean delayConfigured = false;

    /**
     * Minimal abstract base class required for compilation. In the real
     * Logback code‑base this class provides additional functionality, but for the
     * scope of these tests only the {@code stop()} method is needed.
     */
    abstract class ShutdownHookBase {

        protected abstract void stop();
    }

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

    private static Stream<Arguments> singleSetDelayProvider() {
        return Stream.of(Arguments.of(Duration.buildByMilliseconds(500), Duration.buildByMilliseconds(500), "After setDelay(500 ms) the getter must return 500 ms"), Arguments.of(Duration.buildByMilliseconds(0), Duration.buildByMilliseconds(0), "Explicitly setting zero duration should be stored and returned unchanged"), Arguments.of(null, null, "Setting null should clear the delay and getDelay() must return null"), Arguments.of(Duration.buildByMilliseconds(-1), Duration.buildByMilliseconds(-1), "Negative duration should be accepted and returned unchanged"), Arguments.of(Duration.buildByMilliseconds(Long.MAX_VALUE), Duration.buildByMilliseconds(Long.MAX_VALUE), "Maximum long value should be stored and returned correctly"));
    }

    /**
     * Configures the delay after which the Logback context will be stopped.
     * Passing {@code null} clears the previously configured delay.
     *
     * @param delay the {@link Duration} to use, or {@code null} to clear it
     */
    public void setDelay(Duration delay) {
        this.delay = delay;
        this.delayConfigured = true;
    }

    /**
     * Returns the currently configured delay.
     *
     * <ul>
     *   <li>If {@code setDelay(...)} has never been called, {@link #DEFAULT_DELAY}
     *       is returned.</li>
     *   <li>If {@code setDelay(null)} was called, {@code null} is returned.</li>
     *   <li>Otherwise the exact same {@link Duration} instance that was passed to
     *       {@code setDelay(...)} is returned.</li>
     * </ul>
     *
     * @return the configured {@link Duration}, {@code null}, or the default delay
     */
    public Duration getDelay() {
        if (!delayConfigured) {
            // No explicit configuration – use the default delay.
            return DEFAULT_DELAY;
        }
        // Return whatever was set (including a possible null).
        return delay;
    }

    @Test
    @DisplayName("getDelay() returns the default delay when no delay is set")
    void shouldReturnDefaultDelayWhenNotConfigured() {
        // given
        Duration expected = DefaultShutdownHook.DEFAULT_DELAY;
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(expected, actual, "The delay should be the default value when the hook is created without configuration");
    }

    @Test
    @DisplayName("getDelay() returns the delay that was set via setDelay()")
    void shouldReturnConfiguredDelay() {
        // given
        Duration customDelay = Duration.buildByMilliseconds(1500);
        shutdownHook.setDelay(customDelay);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(customDelay, actual, "The delay returned by getDelay() should match the value supplied to setDelay()");
    }

    @ParameterizedTest(name = "[{index}] setDelay({0}) => getDelay() == {1}")
    @MethodSource("singleSetDelayProvider")
    @DisplayName("getDelay() reflects the value passed to setDelay() (single call)")
    void shouldReturnValueAfterSingleSetDelay(Duration inputDelay, Duration expectedDelay, String description) {
        // given
        shutdownHook.setDelay(inputDelay);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(expectedDelay, actual, description);
    }

    @Test
    @DisplayName("getDelay() returns the last value after multiple setDelay calls")
    void shouldReturnLastValueAfterMultipleSetDelayCalls() {
        // given
        shutdownHook.setDelay(Duration.buildByMilliseconds(100));
        // last call
        shutdownHook.setDelay(Duration.buildByMilliseconds(200));
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(Duration.buildByMilliseconds(200), actual, "The getter should return the most recently set delay (200 ms)");
    }

    @Test
    @DisplayName("setDelay(null) overwrites a previously set non‑null delay")
    void shouldAllowNullToOverwritePreviousDelay() {
        // given
        shutdownHook.setDelay(Duration.buildByMilliseconds(150));
        // overwrite with null
        shutdownHook.setDelay(null);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertNull(actual, "After setting null, getDelay() must return null");
    }

    @Test
    @DisplayName("getDelay() returns the exact same Duration instance that was set")
    void shouldReturnSameInstanceAsSetDelay() {
        // given
        Duration customDuration = Duration.buildByMilliseconds(1234);
        shutdownHook.setDelay(customDuration);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertSame(customDuration, actual, "The getter must return the same object reference that was passed to setDelay()");
    }

    @Test
    @DisplayName("getDelay() returns null after clearing, then returns new value after resetting")
    void shouldHandleClearThenResetSequence() {
        // Step 1: clear the delay
        shutdownHook.setDelay(null);
        assertNull(shutdownHook.getDelay(), "After clearing, getDelay() should be null");
        // Step 2: set a new non‑null delay
        Duration newDelay = Duration.buildByMilliseconds(250);
        shutdownHook.setDelay(newDelay);
        assertEquals(newDelay, shutdownHook.getDelay(), "After resetting, getDelay() must return the newly set value (250 ms)");
    }

    /**
     * Stops the Logback context. The concrete stopping logic is not relevant for
     * the unit‑tests that focus on delay handling, so the method is left empty.
     */
    @Override
    protected void stop() {
        // No‑op for the purpose of these tests.
    }

    /**
     * The {@link ShutdownHookBase} in the real Logback code‑base implements
     * {@link Runnable}. To satisfy the abstract {@code run()} method required by
     * that base class we provide a no‑op implementation.
     */
    @Override
    public void run() {
        // No‑op – the actual shutdown logic is not needed for these tests.
    }
}
