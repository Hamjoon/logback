package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AbstractComponentTracker_setTimeout_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete tracker used for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of the test the component is just the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker for each test to avoid cross‑test contamination.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the garbage collector in long test suites.
        tracker = null;
    }

    @Test
    void setTimeout_ShouldUpdateInternalTimeout() {
        // GIVEN
        // an arbitrary timeout value in milliseconds
        long newTimeout = 7_500L;
        // WHEN
        tracker.setTimeout(newTimeout);
        // THEN
        assertEquals(newTimeout, tracker.getTimeout(), "The timeout set via setTimeout(long) must be reflected by getTimeout()");
    }

    @Test
    void setTimeout_ShouldAcceptZeroAndNegativeValues() {
        // GIVEN
        long[] edgeValues = { 0L, -1L, -10_000L };
        for (long value : edgeValues) {
            // WHEN
            tracker.setTimeout(value);
            // THEN
            assertEquals(value, tracker.getTimeout(), "setTimeout should store the provided value even if it is zero or negative");
        }
    }

    /**
     * Parameterized test that covers normal, zero, negative and very large timeout values.
     * The expected behaviour (as per the specification and existing test cases) is that
     * {@code setTimeout} simply stores the supplied value without validation.
     *
     * @param timeout the value passed to {@code setTimeout}
     */
    @ParameterizedTest(name = "setTimeout({0}) should be reflected by getTimeout()")
    @CsvSource({ // normal positive value
    "5000", // edge case: zero
    "0", // edge case: negative value
    "-1000", // Long.MAX_VALUE
    "9223372036854775807" })
    void setTimeout_ShouldStoreProvidedValue(long timeout) {
        // WHEN
        tracker.setTimeout(timeout);
        // THEN
        assertEquals(timeout, tracker.getTimeout(), "The timeout set via setTimeout(long) must be reflected by getTimeout()");
    }

    /**
     * Verifies that subsequent calls to {@code setTimeout} replace the previously stored
     * timeout value. This matches the last test case in the supplied JSON.
     */
    @Test
    void setTimeout_MultipleInvocationsOverwritePreviousValue() {
        // GIVEN
        long firstTimeout = 12_345L;
        long secondTimeout = 67_890L;
        // WHEN – first call
        tracker.setTimeout(firstTimeout);
        assertEquals(firstTimeout, tracker.getTimeout(), "After first setTimeout the stored value should match the first argument");
        // WHEN – second call
        tracker.setTimeout(secondTimeout);
        // THEN
        assertEquals(secondTimeout, tracker.getTimeout(), "The second setTimeout should overwrite the previous value");
    }
}
