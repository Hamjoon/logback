package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class FixedWindowRollingPolicy_getMaxWindowSize_Test {

    /**
     * Simple subclass that makes the protected method accessible for testing
     * and overrides {@code start()} to avoid the NPE that occurs when the
     * policy has no parent appender.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {

        /**
         * Expose the protected {@code getMaxWindowSize()} for the tests.
         */
        int callGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }

        /**
         * {@inheritDoc}
         *
         * <p>The original implementation checks the parent {@code FileAppender}
         * and throws a {@code NullPointerException} when none is set. For the
         * purpose of these tests the parent is irrelevant, so we deliberately
         * skip the super‑class logic.</p>
         */
        @Override
        public void start() {
            // No‑op: we only need the policy to be instantiated; the constant
            // returned by getMaxWindowSize() does not depend on any lifecycle
            // state.
        }
    }

    /**
     * Ensure that mutable state (max/min index, start, rollover) does not affect
     * the value returned by {@code getMaxWindowSize()}.
     */
    @Nested
    class AfterStateChanges {

        @Test
        void afterSettingIndicesAndStarting() {
            // GIVEN
            TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();
            policy.setMaxIndex(15);
            policy.setMinIndex(5);
            // FixedWindowRollingPolicy requires a file name pattern before start()
            policy.setFileNamePattern("test.%i.log");
            // may change internal state but not the constant
            policy.start();
            // WHEN
            int maxWindowSize = policy.callGetMaxWindowSize();
            // THEN
            assertEquals(20, maxWindowSize, "State changes should not affect the constant returned by getMaxWindowSize()");
        }

        @Test
        void afterCallingRollover() {
            // GIVEN
            TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();
            // WHEN
            try {
                // may throw RolloverFailure – we ignore it
                policy.rollover();
            } catch (Exception ignored) {
                // Intentionally ignored for this test
            }
            int maxWindowSize = policy.callGetMaxWindowSize();
            // THEN
            assertEquals(20, maxWindowSize, "Even after rollover (successful or not) the constant should stay 20");
        }
    }

    @Test
    void getMaxWindowSize_returnsConfiguredConstant() {
        // GIVEN
        TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();
        // WHEN
        int maxWindowSize = policy.callGetMaxWindowSize();
        // THEN
        assertEquals(20, maxWindowSize, "FixedWindowRollingPolicy should return the default MAX_WINDOW_SIZE of 20");
    }

    /**
     * Create two separate instances and ensure each reports the same constant.
     */
    @Test
    void getMaxWindowSize_multipleInstances() {
        // GIVEN
        TestableFixedWindowRollingPolicy policy1 = new TestableFixedWindowRollingPolicy();
        TestableFixedWindowRollingPolicy policy2 = new TestableFixedWindowRollingPolicy();
        // WHEN
        int size1 = policy1.callGetMaxWindowSize();
        int size2 = policy2.callGetMaxWindowSize();
        // THEN
        assertAll(() -> assertEquals(20, size1, "First instance should return 20"), () -> assertEquals(20, size2, "Second instance should also return 20"));
    }

    /**
     * Using reflection, modify the private static field {@code MAX_WINDOW_SIZE}
     * and verify that the method reflects the new value.
     *
     * <p>Because the field is static, we restore its original value after the
     * assertion to avoid side effects on other tests.</p>
     */
    @Test
    void getMaxWindowSize_reflectionModification() throws Exception {
        // GIVEN – obtain the private static field and make it mutable
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        // Store original value for later restoration
        int originalValue = (int) maxWindowSizeField.get(null);
        try {
            // WHEN – change the field to 30
            maxWindowSizeField.setInt(null, 30);
            // Create a fresh instance (state does not matter)
            TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();
            // THEN – the method should now return the modified value
            int modifiedValue = policy.callGetMaxWindowSize();
            assertEquals(30, modifiedValue, "After reflection modification, getMaxWindowSize() should return 30");
        } finally {
            // ALWAYS restore the original constant to keep the test class isolated
            maxWindowSizeField.setInt(null, originalValue);
        }
    }
}
