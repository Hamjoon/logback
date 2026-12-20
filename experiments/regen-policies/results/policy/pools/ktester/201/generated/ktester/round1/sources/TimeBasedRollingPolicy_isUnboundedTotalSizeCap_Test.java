package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_Test {

    private TimeBasedRollingPolicy<Object> policy;

    class Exposer extends TimeBasedRollingPolicy<Object> {

        boolean expose() {
            return super.isUnboundedTotalSizeCap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TimeBasedRollingPolicy<>();
        // The policy is not started; we only need the internal state for the test
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; no external resources to clean up
        policy = null;
    }

    /**
     * Helper that uses a subclass to expose the protected {@code isUnboundedTotalSizeCap}
     * method without using reflection or accessing private members.
     */
    private static boolean callIsUnboundedTotalSizeCap(TimeBasedRollingPolicy<Object> p) {
        // Subclass defined inside the helper to keep the test class tidy
        class Exposer extends TimeBasedRollingPolicy<Object> {

            boolean expose() {
                return super.isUnboundedTotalSizeCap();
            }
        }
        // Transfer the protected field value from the original instance.
        // This works because the test class resides in the same package.
        Exposer exposer = new Exposer();
        exposer.totalSizeCap = p.totalSizeCap;
        return exposer.expose();
    }

    /**
     * Supplies the test data for {@link #isUnboundedTotalSizeCap_variousScenarios}.
     *
     * Each {@link Arguments} consists of:
     *   1. A description string,
     *   2. A {@code Consumer} that prepares the {@code policy} instance,
     *   3. The expected boolean outcome.
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// 1. Default construction – should be unbounded
        Arguments.of("Default totalSizeCap (UNBOUNDED_TOTAL_SIZE_CAP)", (java.util.function.Consumer<TimeBasedRollingPolicy<Object>>) p -> {
        }, // No mutation; rely on default initialization
        true), // 2. Bounded totalSizeCap – e.g., 10,000 bytes
        Arguments.of("Bounded totalSizeCap (10_000 bytes)", (java.util.function.Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setTotalSizeCap(new FileSize(10_000L)), false), // 3. Explicitly set to the unbounded constant
        Arguments.of("Explicitly set to UNBOUNDED_TOTAL_SIZE_CAP", (java.util.function.Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setTotalSizeCap(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP)), true));
    }

    @Test
    void isUnboundedTotalSizeCap_returnsTrueWhenUsingDefaultTotalSizeCap() {
        // By default, TimeBasedRollingPolicy initializes totalSizeCap to UNBOUNDED_TOTAL_SIZE_CAP
        // The protected method is accessed via a public wrapper created via a subclass
        assertTrue(callIsUnboundedTotalSizeCap(policy), "Expected isUnboundedTotalSizeCap() to be true with the default totalSizeCap");
    }

    @Test
    void isUnboundedTotalSizeCap_returnsFalseWhenTotalSizeCapIsBounded() {
        // Set a bounded total size cap (e.g., 10 MB)
        policy.setTotalSizeCap(new FileSize(10 * 1024 * 1024L));
        assertFalse(callIsUnboundedTotalSizeCap(policy), "Expected isUnboundedTotalSizeCap() to be false after setting a bounded totalSizeCap");
    }

    @Test
    void isUnboundedTotalSizeCap_returnsTrueWhenTotalSizeCapIsExplicitlySetToUnbounded() {
        // Explicitly set the unbounded constant to verify the method still returns true
        policy.setTotalSizeCap(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP));
        assertTrue(callIsUnboundedTotalSizeCap(policy), "Expected isUnboundedTotalSizeCap() to be true when totalSizeCap is set to UNBOUNDED_TOTAL_SIZE_CAP");
    }

    /**
     * Parameterized test that iterates over the three scenarios defined in the JSON.
     *
     * @param description a short description of the scenario (used for readability)
     * @param configure   a lambda that mutates the {@code policy} before the call
     * @param expected    the expected boolean result from {@code isUnboundedTotalSizeCap()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTestCases")
    void isUnboundedTotalSizeCap_variousScenarios(String description, java.util.function.Consumer<TimeBasedRollingPolicy<Object>> configure, boolean expected) {
        // Apply the scenario‑specific configuration (if any)
        configure.accept(policy);
        // Verify the method result matches the expectation
        assertEquals(expected, callIsUnboundedTotalSizeCap(policy), "Unexpected result for scenario: " + description);
    }
}
