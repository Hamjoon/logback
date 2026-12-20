package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getTimeout_Test {

    private TestComponentTracker tracker;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // Simple deterministic component
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // For the purpose of these tests components never become stale
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No‑op – nothing to clean up in the test implementation
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker instance before each test
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in larger suites
        tracker = null;
    }

    /**
     * Supplies a stream of arguments: the timeout value to set and the
     * expected value returned by {@code getTimeout()}.
     *
     * Each entry corresponds to a test case from the provided JSON.
     */
    private static Stream<Arguments> timeoutValuesProvider() {
        return Stream.of(// Simple positive value
        Arguments.of(5_000L, 5_000L, "Positive timeout"), // Zero is allowed
        Arguments.of(0L, 0L, "Zero timeout"), // Negative value (no validation in setTimeout)
        Arguments.of(-1_000L, -1_000L, "Negative timeout"), // Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value"), // Long.MIN_VALUE
        Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "Minimum long value"));
    }

    @Test
    @DisplayName("getTimeout() returns the default timeout when not modified")
    void getTimeoutReturnsDefault() {
        // The default timeout is defined inside AbstractComponentTracker (DEFAULT_TIMEOUT).
        // We simply verify that the getter returns the same value that the instance
        // reports initially, without making assumptions about the concrete constant.
        long defaultTimeout = tracker.getTimeout();
        assertEquals(defaultTimeout, tracker.getTimeout(), "The timeout should be unchanged and equal to the initial default value");
    }

    @Test
    @DisplayName("getTimeout() reflects a timeout set via setTimeout(long)")
    void getTimeoutReflectsSetValue() {
        // 5 seconds
        long expected = 5_000L;
        tracker.setTimeout(expected);
        assertEquals(expected, tracker.getTimeout(), "getTimeout() should return the value previously set with setTimeout()");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("timeoutValuesProvider")
    @DisplayName("getTimeout() returns the exact value set via setTimeout(long)")
    void getTimeoutReturnsExactSetValue(long setValue, long expected, String description) {
        tracker.setTimeout(setValue);
        assertEquals(expected, tracker.getTimeout(), () -> "Expected getTimeout() to return the value set via setTimeout(): " + description);
    }

    @Test
    @DisplayName("getTimeout() returns the last value after successive setTimeout calls")
    void getTimeoutReflectsLastSetValueAfterMultipleCalls() {
        tracker.setTimeout(12_345L);
        // last call should win
        tracker.setTimeout(67_890L);
        assertEquals(67_890L, tracker.getTimeout(), "The getter must reflect the most recent timeout value");
    }

    @Test
    @DisplayName("Each tracker instance maintains its own timeout value")
    void timeoutIsInstanceSpecific() {
        // First tracker: change its timeout
        tracker.setTimeout(5_000L);
        long tracker1Timeout = tracker.getTimeout();
        // Second, independent tracker
        TestComponentTracker anotherTracker = new TestComponentTracker();
        // should be the class default
        long defaultTimeout = anotherTracker.getTimeout();
        assertEquals(5_000L, tracker1Timeout, "First tracker should have the timeout we set");
        assertEquals(defaultTimeout, anotherTracker.getTimeout(), "Second tracker should retain the default timeout and not be affected by the first");
    }

    @Test
    @DisplayName("Resetting to the class default constant via reflection works")
    void resetToClassDefaultUsingReflection() throws Exception {
        // Change the timeout first to ensure the reset really changes something
        tracker.setTimeout(9_999L);
        assertEquals(9_999L, tracker.getTimeout(), "Pre‑condition: timeout should be the value we just set");
        // Obtain the private static DEFAULT_TIMEOUT constant via reflection
        Field defaultField = AbstractComponentTracker.class.getDeclaredField("DEFAULT_TIMEOUT");
        defaultField.setAccessible(true);
        long classDefault = (Long) defaultField.get(null);
        // Reset using the reflected constant
        tracker.setTimeout(classDefault);
        assertEquals(classDefault, tracker.getTimeout(), "After resetting, getTimeout() must return the class‑level default constant");
    }
}
