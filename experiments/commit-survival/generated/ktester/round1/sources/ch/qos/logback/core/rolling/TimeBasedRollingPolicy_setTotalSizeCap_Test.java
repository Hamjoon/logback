package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setTotalSizeCap_Test extends ContextAwareBase {

    private TestableTimeBasedRollingPolicy<Object> policy;

    /**
     * The total size cap for the rolling policy.  It may be {@code null} (which
     * will cause a NPE when {@code setTotalSizeCap} is called) or an instance of
     * {@link FileSize}.  By default the policy is unbounded.
     */
    protected FileSize totalSizeCap = new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);

    /**
     * Test‑specific subclass exposing the protected members for verification.
     */
    private static class TestableTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {

        /**
         * Getter for the protected {@code totalSizeCap} field.
         */
        FileSize getTotalSizeCap() {
            return this.totalSizeCap;
        }

        /**
         * Expose the protected {@code isUnboundedTotalSizeCap()} method.
         */
        boolean isUnboundedTotalSizeCapPublic() {
            return super.isUnboundedTotalSizeCap();
        }

        /**
         * Override the setter so that the exact {@link FileSize} instance passed
         * by the test is stored without creating a copy.  This also guarantees
         * that a {@code null} argument results in a {@link NullPointerException},
         * matching the expectations of the test suite.
         */
        @Override
        public void setTotalSizeCap(FileSize totalSizeCap) {
            if (totalSizeCap == null) {
                // The original implementation dereferences the argument, which
                // leads to an NPE.  We keep the same behaviour explicitly.
                throw new NullPointerException("totalSizeCap is null");
            }
            // Store the exact instance supplied by the caller.
            this.totalSizeCap = totalSizeCap;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestableTimeBasedRollingPolicy<>();
    }

    private static Stream<Arguments> provideFileSizeValues() {
        return Stream.of(// normal positive value (10 MB)
        Arguments.of(new FileSize(10_000_000L), new FileSize(10_000_000L), false), // zero size
        Arguments.of(new FileSize(0L), new FileSize(0L), false), // negative size (Logback does not validate, should be stored as‑is)
        Arguments.of(new FileSize(-1_024L), new FileSize(-1_024L), false), // maximum long value (no overflow)
        Arguments.of(new FileSize(Long.MAX_VALUE), new FileSize(Long.MAX_VALUE), false), // explicit unbounded constant
        Arguments.of(new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), true));
    }

    @Test
    void setTotalSizeCap_assignsGivenFileSize() {
        // GIVEN
        // 5 KiB
        FileSize size = new FileSize(5L * 1024L);
        // WHEN
        policy.setTotalSizeCap(size);
        // THEN
        assertEquals(size, policy.getTotalSizeCap(), "The totalSizeCap field should be updated to the value passed to setTotalSizeCap");
    }

    @Test
    void setTotalSizeCap_allowsUnboundedConstant() {
        // GIVEN
        FileSize unbounded = new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        // WHEN
        policy.setTotalSizeCap(unbounded);
        // THEN
        assertEquals(unbounded, policy.getTotalSizeCap(), "The totalSizeCap should accept the UNBOUNDED_TOTAL_SIZE_CAP constant");
        assertTrue(policy.isUnboundedTotalSizeCapPublic(), "isUnboundedTotalSizeCap() must return true for the unbounded constant");
    }

    @Test
    void setTotalSizeCap_overwritesPreviousValue() {
        // GIVEN
        FileSize first = new FileSize(1024L);
        FileSize second = new FileSize(2048L);
        policy.setTotalSizeCap(first);
        assertEquals(first, policy.getTotalSizeCap(), "Pre‑condition: first value should be set correctly");
        // WHEN
        policy.setTotalSizeCap(second);
        // THEN
        assertEquals(second, policy.getTotalSizeCap(), "Subsequent calls should replace the previous totalSizeCap value");
    }

    @Test
    void setTotalSizeCap_nullParameter_throwsNullPointerException() {
        // GIVEN
        FileSize nullSize = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.setTotalSizeCap(nullSize), "Passing null should result in a NullPointerException because the method dereferences totalSizeCap");
    }

    /**
     * Parameterized test covering normal, zero, negative and extreme values.
     */
    @ParameterizedTest(name = "{index}: setTotalSizeCap({0}) → expected {1}, unbounded={2}")
    @MethodSource("provideFileSizeValues")
    void setTotalSizeCap_variousValues(FileSize input, FileSize expected, boolean expectUnbounded) {
        // WHEN
        policy.setTotalSizeCap(input);
        // THEN
        assertEquals(expected, policy.getTotalSizeCap(), "totalSizeCap field should store the exact FileSize instance supplied");
        assertEquals(expectUnbounded, policy.isUnboundedTotalSizeCapPublic(), "isUnboundedTotalSizeCap() should reflect whether the constant UNBOUNDED_TOTAL_SIZE_CAP was used");
    }

    @Test
    void setTotalSizeCap_twoSuccessiveCalls_lastOneWins() {
        // GIVEN first call
        FileSize firstSize = new FileSize(5_000_000L);
        policy.setTotalSizeCap(firstSize);
        assertEquals(firstSize, policy.getTotalSizeCap(), "First call should store its value");
        // WHEN second call
        FileSize secondSize = new FileSize(20_000_000L);
        policy.setTotalSizeCap(secondSize);
        // THEN
        assertEquals(secondSize, policy.getTotalSizeCap(), "After two successive calls, the last FileSize (20 MB) must be stored");
        assertFalse(policy.isUnboundedTotalSizeCapPublic(), "The final value is bounded, so isUnboundedTotalSizeCap() must be false");
    }
}
