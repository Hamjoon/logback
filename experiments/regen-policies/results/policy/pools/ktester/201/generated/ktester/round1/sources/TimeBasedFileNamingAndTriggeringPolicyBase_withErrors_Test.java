package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_Test {

    // concrete instance of the abstract base class
    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The concrete subclass does not need any special configuration for the
        // withErrors() behaviour; a plain instance is sufficient.
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and avoid accidental reuse between tests.
        policy = null;
    }

    @Test
    void withErrorsChangesErrorFreeFlag() {
        // pre‑condition: the policy should be error‑free right after construction
        assertTrue(policy.isErrorFree(), "Policy should start error‑free");
        // invoke the protected method – allowed because the test class is in the
        // same package as the target class
        policy.withErrors();
        // post‑condition: the flag must now be false
        assertFalse(policy.isErrorFree(), "Policy should report errors after withErrors()");
    }

    @Test
    void withErrorsIdempotent() {
        // call the method twice; the flag must stay false after the first call
        policy.withErrors();
        assertFalse(policy.isErrorFree(), "First call should set errorFree to false");
        // second call should not flip the flag back
        policy.withErrors();
        assertFalse(policy.isErrorFree(), "Second call must keep errorFree false");
    }

    /**
     * Verify the initial state of a freshly constructed policy.
     * The {@code errorFree} flag should be {@code true} before any operation.
     */
    @Test
    void initialStateIsErrorFree() {
        assertTrue(policy.isErrorFree(), "A newly created policy must start in an error‑free state");
    }

    /**
     * Simulate an error state that was set by some other internal helper and then
     * call {@code withErrors()} again. The flag must stay {@code false} and no
     * exception should be thrown.
     */
    @Test
    void withErrorsAfterPriorErrorState() {
        // Simulate prior error (could be via another protected helper in a real subclass)
        // first error set
        policy.withErrors();
        assertFalse(policy.isErrorFree(), "First call should set errorFree to false");
        // Second call – should remain false and be safe
        assertDoesNotThrow(() -> policy.withErrors(), "Calling withErrors() when already in error state must not throw");
        assertFalse(policy.isErrorFree(), "Flag must stay false after a second withErrors() call");
    }
}
