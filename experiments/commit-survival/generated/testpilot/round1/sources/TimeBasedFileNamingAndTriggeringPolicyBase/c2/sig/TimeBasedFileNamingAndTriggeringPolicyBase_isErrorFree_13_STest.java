package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_13_STest {

    /**
     * Minimal concrete subclass that exposes the protected {@code isErrorFree()}
     * method for testing. All abstract methods are implemented as no‑ops because
     * they are irrelevant for the behaviour under test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void setFileNamePattern(String pattern) {
            // no‑op for test
        }

        @Override
        public String getFileNamePattern() {
            return null; // not used in this test
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false; // not relevant for this test
        }

        /** Exposes the protected method so the test can call it. */
        public boolean publicIsErrorFree() {
            return isErrorFree();
        }
    }

    @Test
    public void testIsErrorFree() {
        TestPolicy policy = new TestPolicy();

        // Initially the policy should be error‑free.
        assertTrue("Policy should be error‑free before any errors are recorded",
                policy.publicIsErrorFree());

        // Record an error via the ContextAwareBase API.
        policy.addError("simulated error for testing");

        // After an error has been added, the policy must report not error‑free.
        assertFalse("Policy should report not error‑free after an error is recorded",
                policy.publicIsErrorFree());
    }
}
