package ch.qos.logback.core.rolling;

import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_SBTest {

    /**
     * Minimal concrete implementation of the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase} so that we can
     * exercise the {@code isStarted()} method.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void setFileNamePattern(String pattern) {
            // No‑op for the test
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null; // Not needed for this test
        }

        @Override
        public void rollover() {
            // No‑op for the test
        }

        /**
         * The {@code TriggeringPolicy} interface (implemented by the base class)
         * defines {@code isTriggeringEvent(File, E)}.  For this test we simply
         * return {@code false} because the triggering logic is irrelevant.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        // No need to override start() / stop() – they are inherited from
        // ContextAwareBase (via the base class) and correctly manage the
        // {@code started} flag.
    }

    @Test
    public void testIsStarted() {
        TestPolicy policy = new TestPolicy();

        // Initially the policy has not been started.
        assertFalse("Policy should not be started before start() is called",
                policy.isStarted());

        // Starting the policy should flip the internal flag.
        policy.start();
        assertTrue("Policy should be started after start() is called",
                policy.isStarted());

        // Stopping the policy should reset the flag.
        policy.stop();
        assertFalse("Policy should not be started after stop() is called",
                policy.isStarted());
    }
}
