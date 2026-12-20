package ch.qos.logback.core.rolling;

import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#isErrorFree()}.
 *
 * <p>The concrete subclass implements only the abstract members that are
 * required for compilation; their bodies are no‑ops because the behaviour
 * under test does not depend on them.</p>
 */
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

        /**
         * New signature introduced in recent Logback versions:
         * {@code boolean isTriggeringEvent(File activeFile, Object event)}.
         * The test does not need any triggering logic, so we simply return
         * {@code false}.
         */
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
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
