package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_isErrorFree_Test {

    private TestPolicy policy;

    private SimplePolicy simplePolicy;

    private StartErrorPolicy startErrorPolicy;

    private CleanStartPolicy cleanStartPolicy;

    /**
     * Concrete subclass used only for testing.  It implements the single
     * abstract method {@code computeNextCheck} and provides a public helper
     * {@code triggerError()} that calls the protected {@code withErrors()}
     * method of the base class.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        protected long computeNextCheck(long timestamp) {
            // For the purpose of these tests the actual computation is irrelevant.
            return 0L;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Simple stub implementation – the tests do not depend on its behaviour.
            return false;
        }

        /**
         * Expose the protected {@code withErrors()} method for the test.
         */
        void triggerError() {
            super.withErrors();
        }
    }

    /**
     * Minimal concrete implementation – used for the basic default‑state tests.
     */
    private static class SimplePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        protected long computeNextCheck(long timestamp) {
            // irrelevant for these tests
            return 0L;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Simple stub implementation – the tests do not depend on its behaviour.
            return false;
        }

        /**
         * Expose the protected {@code withErrors()} method for the test.
         */
        void triggerError() {
            super.withErrors();
        }
    }

    /**
     * Subclass that deliberately records an error during {@code start()}.
     */
    private static class StartErrorPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        protected long computeNextCheck(long timestamp) {
            return 0L;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Simple stub implementation – the tests do not depend on its behaviour.
            return false;
        }

        @Override
        public void start() {
            // Simulate a mis‑configuration that causes an error.
            super.withErrors();
            // Still invoke the original start logic (if any) to keep the lifecycle realistic.
            super.start();
        }
    }

    /**
     * Subclass that performs a clean start (no error recorded).
     */
    private static class CleanStartPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        protected long computeNextCheck(long timestamp) {
            return 0L;
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Simple stub implementation – the tests do not depend on its behaviour.
            return false;
        }

        @Override
        public void start() {
            // No call to withErrors(); a perfectly healthy start.
            super.start();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestPolicy();
        simplePolicy = new SimplePolicy();
        startErrorPolicy = new StartErrorPolicy();
        cleanStartPolicy = new CleanStartPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        policy = null;
        simplePolicy = null;
        startErrorPolicy = null;
        cleanStartPolicy = null;
    }

    @Test
    void isErrorFreeReturnsTrueByDefault() {
        // GIVEN a freshly created policy (no errors have been recorded)
        // WHEN we query the error‑free flag
        boolean result = policy.isErrorFree();
        // THEN it should be true
        assertTrue(result, "Policy should be error‑free immediately after construction");
    }

    @Test
    void isErrorFreeReturnsFalseAfterErrorIsRecorded() {
        // GIVEN a policy that has recorded an error via the protected method
        policy.triggerError();
        // WHEN we query the error‑free flag
        boolean result = policy.isErrorFree();
        // THEN it should be false
        assertFalse(result, "Policy should report not error‑free after withErrors() is invoked");
    }

    @Test
    @DisplayName("Initial state – errorFree should be true")
    void initialState_isErrorFreeTrue() {
        // GIVEN a freshly constructed policy
        // WHEN querying the flag
        boolean result = simplePolicy.isErrorFree();
        // THEN it must be true
        assertTrue(result, "A newly created policy must be error‑free");
    }

    @Test
    @DisplayName("After invoking withErrors() directly – errorFree should be false")
    void afterWithErrors_directCall_isErrorFreeFalse() {
        // GIVEN a policy that records an error via the exposed helper
        simplePolicy.triggerError();
        // WHEN querying the flag
        boolean result = simplePolicy.isErrorFree();
        // THEN it must be false
        assertFalse(result, "Policy should report not error‑free after withErrors() is called");
    }

    @Test
    @DisplayName("Error flag after start() that records an error")
    void afterStartWithError_isErrorFreeFalse() {
        // GIVEN a subclass whose start() deliberately records an error
        startErrorPolicy.start();
        // WHEN querying the flag
        boolean result = startErrorPolicy.isErrorFree();
        // THEN it must be false
        assertFalse(result, "Policy should be not error‑free after start() records an error");
    }

    @Test
    @DisplayName("Error flag after a clean start – should remain true")
    void afterCleanStart_isErrorFreeTrue() {
        // GIVEN a subclass that starts without calling withErrors()
        cleanStartPolicy.start();
        // WHEN querying the flag
        boolean result = cleanStartPolicy.isErrorFree();
        // THEN it must stay true
        assertTrue(result, "Policy should remain error‑free after a successful start");
    }

    @Test
    @DisplayName("Error flag after stop() following a prior error – must stay false")
    void afterErrorThenStop_isErrorFreeFalse() {
        // GIVEN a policy that first records an error
        simplePolicy.triggerError();
        // AND then stop() is called (base implementation does not reset the flag)
        simplePolicy.stop();
        // WHEN querying the flag
        boolean result = simplePolicy.isErrorFree();
        // THEN it must still be false
        assertFalse(result, "Error flag should stay false after stop() when an error was previously recorded");
    }

    @Test
    @DisplayName("Error flag after successful stop following a clean start – should stay true")
    void afterCleanStartThenStop_isErrorFreeTrue() {
        // GIVEN a clean start
        cleanStartPolicy.start();
        // WHEN stop() is invoked
        cleanStartPolicy.stop();
        // THEN the error‑free flag must still be true
        assertTrue(cleanStartPolicy.isErrorFree(), "Policy should remain error‑free after stop() when no errors occurred");
    }
}
