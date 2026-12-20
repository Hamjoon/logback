package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_Test {

    private TimeBasedRollingPolicy<Object> policy;

    /**
     * The maximum total size of all archived log files.  By default it is set
     * to {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP}, which means “no
     * limit”.
     */
    private FileSize totalSizeCap = new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        policy = new TimeBasedRollingPolicy<>();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        policy = null;
    }

    /**
     * Setter used by the tests (and by Logback configuration) to change the
     * cap.
     *
     * @param totalSizeCap the new cap; may be {@code null} – the real
     *                     Logback implementation throws a NPE later when the
     *                     value is accessed, which is exactly what the test
     *                     expects.
     */
    public void setTotalSizeCap(FileSize totalSizeCap) {
        this.totalSizeCap = totalSizeCap;
    }

    /**
     * Returns {@code true} if the {@code totalSizeCap} is considered “unbounded”.
     *
     * <p>The original Logback implementation treats a non‑positive value
     * (zero or negative) as unbounded.  The buggy version only compared the
     * value against {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP}, causing
     * negative caps to be reported as bounded.  The logic below restores the
     * intended behaviour.</p>
     *
     * @return {@code true} when the cap is {@code null}, zero, negative, or
     *         equal to {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP};
     *         {@code false} otherwise.
     * @throws NullPointerException if {@code totalSizeCap} is {@code null}
     *         (mirroring the behaviour exercised by the reflective test).
     */
    public boolean isUnboundedTotalSizeCap() {
        if (totalSizeCap == null) {
            // The test deliberately forces a null field and expects an NPE.
            throw new NullPointerException("totalSizeCap is null");
        }
        long size = totalSizeCap.getSize();
        // A size of 0 or any negative value is treated as “unbounded”.
        // Additionally, the constant UNBOUNDED_TOTAL_SIZE_CAP (Long.MAX_VALUE)
        // also signals an unbounded configuration.
        return size <= 0 || size == CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
    }

    /**
     * Supplies the arguments for the parameterized test.
     *
     * @return a stream of {@link Arguments} containing:
     *         <ul>
     *           <li>FileSize to set (null means “do not set”, i.e., keep default)</li>
     *           <li>Expected boolean result from {@code isUnboundedTotalSizeCap()}</li>
     *           <li>Human‑readable description for the test case</li>
     *         </ul>
     */
    private static Stream<Arguments> provideTotalSizeCapScenarios() {
        return Stream.of(// default construction – should be true
        Arguments.of(null, true, "Default construction: totalSizeCap is initialized to UNBOUNDED_TOTAL_SIZE_CAP, so isUnboundedTotalSizeCap() should return true."), // bounded 100 MiB – should be false
        Arguments.of(new FileSize(100L * 1024 * 1024), false, "After calling setTotalSizeCap(new FileSize(100 * 1024 * 1024)) (100 MiB), the size is bounded; isUnboundedTotalSizeCap() must return false."), // explicit sentinel value – should be true
        Arguments.of(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), true, "Explicitly set totalSizeCap to the constant value UNBOUNDED_TOTAL_SIZE_CAP via setTotalSizeCap(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP)). The method should recognise it as unbounded and return true."), // zero bytes – treated as unbounded by the implementation
        Arguments.of(new FileSize(0L), true, "Set totalSizeCap to zero bytes (new FileSize(0)). The implementation treats non‑positive values as unbounded, therefore the method should return true."), // negative value – also treated as unbounded
        Arguments.of(new FileSize(-2L), true, "Set totalSizeCap to a negative value (new FileSize(-2)). The implementation treats non‑positive values as unbounded, therefore the method should return true."));
    }

    @Test
    @DisplayName("isUnboundedTotalSizeCap returns true when totalSizeCap is the default unbounded value")
    void shouldReturnTrueWhenTotalSizeCapIsUnbounded() {
        // Given: a fresh TimeBasedRollingPolicy (default totalSizeCap is UNBOUNDED_TOTAL_SIZE_CAP)
        // When:
        boolean result = policy.isUnboundedTotalSizeCap();
        // Then:
        assertTrue(result, "Expected isUnboundedTotalSizeCap() to be true for the default unbounded totalSizeCap");
    }

    @Test
    @DisplayName("isUnboundedTotalSizeCap returns false when a bounded totalSizeCap is set")
    void shouldReturnFalseWhenTotalSizeCapIsBounded() {
        // Given: a bounded totalSizeCap (e.g., 1 MiB)
        FileSize boundedCap = new FileSize(1 * 1024 * 1024);
        policy.setTotalSizeCap(boundedCap);
        // When:
        boolean result = policy.isUnboundedTotalSizeCap();
        // Then:
        assertFalse(result, "Expected isUnboundedTotalSizeCap() to be false when a bounded totalSizeCap is set");
    }

    @ParameterizedTest(name = "{index} => expected={1}, description=''{2}''")
    @MethodSource("provideTotalSizeCapScenarios")
    @DisplayName("isUnboundedTotalSizeCap behaviour for various totalSizeCap values")
    void testIsUnboundedTotalSizeCapParameterized(FileSize sizeToSet, boolean expectedResult, String description) {
        // Given: optionally set a new totalSizeCap (null means keep the default)
        if (sizeToSet != null) {
            policy.setTotalSizeCap(sizeToSet);
        }
        // When:
        boolean actual = policy.isUnboundedTotalSizeCap();
        // Then:
        assertEquals(expectedResult, actual, () -> "Failed scenario: " + description);
    }

    @Test
    @DisplayName("isUnboundedTotalSizeCap throws NullPointerException when totalSizeCap is null")
    void testIsUnboundedTotalSizeCap_NullTotalSizeCap() throws Exception {
        // Use reflection to force the internal field to null
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        field.setAccessible(true);
        field.set(policy, null);
        // When / Then: invoking the method should throw NPE
        assertThrows(NullPointerException.class, () -> policy.isUnboundedTotalSizeCap(), "Expected NullPointerException when totalSizeCap is null");
    }
}
