package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_getDelay_Test {

    private DefaultShutdownHook shutdownHook;

    private Duration customDelay;

    @BeforeEach
    void setupBeforeEach() {
        shutdownHook = new DefaultShutdownHook();
        customDelay = Duration.buildByMilliseconds(1234);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references for GC
        shutdownHook = null;
        customDelay = null;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// setDelay(Duration.ofSeconds(1.5)) -> 1500 ms
        Arguments.of(Duration.buildByMilliseconds(1500), Duration.buildByMilliseconds(1500), "After setDelay(1500 ms) the getter must return 1500 ms"), // setDelay(null) -> null
        Arguments.of(null, null, "If setDelay(null) is called, getDelay() should return null"));
    }

    private static Stream<Arguments> multipleUpdatesProvider() {
        return Stream.of(Arguments.of(Duration.buildByMilliseconds(2000), Duration.buildByMilliseconds(500), Duration.buildByMilliseconds(500), "Two successive updates, last one (500 ms) should win"), Arguments.of(Duration.buildByMilliseconds(1234), Duration.buildByMilliseconds(0), Duration.buildByMilliseconds(0), "Reset to zero after a non‑zero value"));
    }

    @Test
    void getDelay_returnsDefaultDelay_whenNotModified() {
        // given: a freshly created DefaultShutdownHook (already set up in @BeforeEach)
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(DefaultShutdownHook.DEFAULT_DELAY, actualDelay, "The delay should be the default value when not explicitly set");
    }

    @Test
    void getDelay_returnsSetDelay_afterSetDelayCalled() {
        // given
        shutdownHook.setDelay(customDelay);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(customDelay, actualDelay, "The delay returned should match the value set via setDelay()");
    }

    // ---------- basic behavior (excluding the default case) ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicBehaviorProvider")
    void getDelay_basicBehavior(Duration delayToSet, Duration expectedDelay, String description) {
        // given
        // delayToSet may be null
        shutdownHook.setDelay(delayToSet);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(expectedDelay, actual, () -> "Basic behavior test failed: " + description);
    }

    // ---------- multiple updates ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("multipleUpdatesProvider")
    void getDelay_multipleUpdates(Duration first, Duration second, Duration expected, String description) {
        // given
        shutdownHook.setDelay(first);
        shutdownHook.setDelay(second);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(expected, actual, () -> "Multiple updates test failed: " + description);
    }

    // ---------- reference equality ----------
    @Test
    void getDelay_returnsSameInstance_asSetDelay() {
        // given
        Duration d = Duration.buildByMilliseconds(2500);
        shutdownHook.setDelay(d);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertSame(d, actual, "The getter must return the exact same Duration instance that was set");
    }

    // ---------- large duration ----------
    @Test
    void getDelay_handlesMaximumLongValue() {
        // given
        Duration max = Duration.buildByMilliseconds(Long.MAX_VALUE);
        shutdownHook.setDelay(max);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(max, actual, "The getter should correctly return a Duration built from Long.MAX_VALUE");
        assertSame(max, actual, "Reference equality should also hold for the maximum value");
    }

    // ---------- reset to null after non‑null ----------
    @Test
    void getDelay_returnsNull_afterResetFromNonNull() {
        // given
        // non‑null first
        shutdownHook.setDelay(Duration.buildByMilliseconds(2000));
        // reset to null
        shutdownHook.setDelay(null);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertNull(actual, "After setting null, getDelay() must return null");
    }

    // ---------- negative duration handling ----------
    @Test
    void getDelay_allowsNegativeDuration() {
        // given
        Duration negative = Duration.buildByMilliseconds(-100);
        shutdownHook.setDelay(negative);
        // when
        Duration actual = shutdownHook.getDelay();
        // then
        assertEquals(negative, actual, "Negative durations should be stored and returned unchanged");
    }
}
