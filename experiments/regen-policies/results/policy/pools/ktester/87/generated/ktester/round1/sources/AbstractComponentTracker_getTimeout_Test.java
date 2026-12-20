package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AbstractComponentTracker_getTimeout_Test {

    private TestComponentTracker tracker;

    /**
     * Holds the default timeout value defined in {@link AbstractComponentTracker}.
     */
    private static long DEFAULT_TIMEOUT;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Simple component: just return the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // For the purpose of these tests, components never become stale.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No‑op for the test implementation.
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the default timeout by creating a fresh tracker and reading its value.
        TestComponentTracker tmp = new TestComponentTracker();
        DEFAULT_TIMEOUT = tmp.getTimeout();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker instance for each test.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        tracker = null;
    }

    /**
     * Provides timeout values together with a flag indicating whether the value
     * should be set before invoking {@code getTimeout()}.
     *
     * The first entry represents the default‑value scenario (no prior call to
     * {@code setTimeout}).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> timeoutProvider() {
        return Stream.of(// group: getTimeout
        org.junit.jupiter.params.provider.Arguments.of(false, DEFAULT_TIMEOUT, "default timeout (no setTimeout call)"), org.junit.jupiter.params.provider.Arguments.of(true, 5_000L, "positive timeout"), org.junit.jupiter.params.provider.Arguments.of(true, 0L, "zero timeout"), org.junit.jupiter.params.provider.Arguments.of(true, -1_000L, "negative timeout"));
    }

    @Test
    void getTimeout_ShouldReturnDefaultValue_WhenNotModified() {
        // The default timeout is defined in the abstract class.
        // We simply verify that the method returns the current field value.
        long actual = tracker.getTimeout();
        // The default is whatever the abstract class initialises it to.
        // The test asserts that the method does not throw and returns a non‑negative value.
        assertTrue(actual >= 0, "Default timeout should be non‑negative");
    }

    @Test
    void getTimeout_ShouldReturnValueSetViaSetTimeout() {
        // 5 seconds
        long expected = 5_000L;
        tracker.setTimeout(expected);
        assertEquals(expected, tracker.getTimeout(), "getTimeout() must return the value previously set with setTimeout()");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("timeoutProvider")
    void getTimeout_VariousValues(boolean setFirst, long expected, String description) {
        if (setFirst) {
            tracker.setTimeout(expected);
        }
        long actual = tracker.getTimeout();
        assertEquals(expected, actual, () -> "Expected timeout to be " + expected + " for case: " + description);
    }

    @Test
    void getTimeout_ShouldHandleLongMaxValue() {
        tracker.setTimeout(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, tracker.getTimeout(), "getTimeout() must correctly return Long.MAX_VALUE");
    }

    @Test
    void getTimeout_ShouldHandleLongMinValue() {
        tracker.setTimeout(Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, tracker.getTimeout(), "getTimeout() must correctly return Long.MIN_VALUE");
    }

    @Test
    void getTimeout_ShouldHandleIntegerMaxValueAsLong() {
        // 2147483647L
        long intMax = Integer.MAX_VALUE;
        tracker.setTimeout(intMax);
        assertEquals(intMax, tracker.getTimeout(), "getTimeout() must correctly return Integer.MAX_VALUE as a long");
    }

    @Test
    void getTimeout_LastSetWinsWhenCalledMultipleTimes() {
        tracker.setTimeout(1_000L);
        // last invocation should win
        tracker.setTimeout(12_345L);
        assertEquals(12_345L, tracker.getTimeout(), "The most recent setTimeout value should be reflected by getTimeout()");
    }

    @Test
    void getTimeout_CanBeResetToDefaultAfterChange() {
        // Change to a non‑default value first.
        tracker.setTimeout(2_000L);
        assertEquals(2_000L, tracker.getTimeout(), "Timeout should reflect the intermediate non‑default value");
        // Reset back to the original default.
        tracker.setTimeout(DEFAULT_TIMEOUT);
        assertEquals(DEFAULT_TIMEOUT, tracker.getTimeout(), "Timeout should be reset to the original default value");
    }
}
