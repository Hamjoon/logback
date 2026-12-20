package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class InterruptUtil_unmaskInterruptFlag_Test {

    @Mock
    Context // mock is sufficient – InterruptUtil only stores it
    mockContext;

    /**
     * Helper subclass that records calls to {@code addError}.
     */
    static class TestInterruptUtil extends InterruptUtil {

        private final List<String> errorMessages = new ArrayList<>();

        private final List<Throwable> errorThrowables = new ArrayList<>();

        TestInterruptUtil(Context ctx) {
            super(ctx);
        }

        @Override
        public void addError(String msg, Throwable t) {
            errorMessages.add(msg);
            errorThrowables.add(t);
        }

        boolean hasError() {
            return !errorMessages.isEmpty();
        }

        String getErrorMessage() {
            return errorMessages.isEmpty() ? null : errorMessages.get(0);
        }

        Throwable getErrorThrowable() {
            return errorThrowables.isEmpty() ? null : errorThrowables.get(0);
        }
    }

    /**
     * Clears the interrupt flag after each test so that one test does not affect another.
     */
    @AfterEach
    void clearInterruptFlag() {
        // Thread.interrupted() clears the flag and returns the previous state.
        Thread.interrupted();
    }

    @Test
    void unmaskInterruptFlag_restoresInterruptWhenPreviouslyInterrupted() {
        // -------------------------------------------------
        // given: the current thread is already interrupted
        // -------------------------------------------------
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "pre‑condition: thread must be interrupted before constructing InterruptUtil");
        // -------------------------------------------------
        // when: we create the util (records the flag) and then clear it
        // -------------------------------------------------
        InterruptUtil iu = new InterruptUtil(mockContext);
        // clear the flag so we can observe the effect of unmaskInterruptFlag()
        Thread.interrupted();
        // -------------------------------------------------
        // and: invoke the method under test
        // -------------------------------------------------
        iu.unmaskInterruptFlag();
        // -------------------------------------------------
        // then: the thread must be interrupted again
        // -------------------------------------------------
        assertTrue(Thread.currentThread().isInterrupted(), "unmaskInterruptFlag should re‑interrupt the thread when it was previously interrupted");
    }

    @Test
    void unmaskInterruptFlag_doesNothingWhenNotPreviouslyInterrupted() {
        // -------------------------------------------------
        // given: the current thread is NOT interrupted
        // -------------------------------------------------
        assertFalse(Thread.currentThread().isInterrupted(), "pre‑condition: thread must NOT be interrupted before constructing InterruptUtil");
        // -------------------------------------------------
        // when: we create the util (records false) and invoke the method
        // -------------------------------------------------
        InterruptUtil iu = new InterruptUtil(mockContext);
        iu.unmaskInterruptFlag();
        // -------------------------------------------------
        // then: the interrupt flag must still be clear
        // -------------------------------------------------
        assertFalse(Thread.currentThread().isInterrupted(), "unmaskInterruptFlag must NOT set the interrupt flag when it was not previously set");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unmaskInterruptFlag_whenPreviouslyInterruptedIsFalse_doesNothing() {
        // given: current thread is NOT interrupted
        assertFalse(Thread.currentThread().isInterrupted(), "pre‑condition: thread must NOT be interrupted before constructing InterruptUtil");
        // when: create util (records false) and invoke the method
        TestInterruptUtil iu = new TestInterruptUtil(mockContext);
        iu.unmaskInterruptFlag();
        // then: interrupt flag stays clear and no error is logged
        assertFalse(Thread.currentThread().isInterrupted(), "unmaskInterruptFlag must NOT set the interrupt flag when it was not previously set");
        assertFalse(iu.hasError(), "addError must not be called when previouslyInterrupted is false");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unmaskInterruptFlag_whenPreviouslyInterruptedIsTrue_reinterruptsThread() {
        // given: thread is interrupted before constructing the util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "pre‑condition: thread must be interrupted before constructing InterruptUtil");
        // when: create util (records true) and clear the flag so we can observe the effect
        TestInterruptUtil iu = new TestInterruptUtil(mockContext);
        // clear flag
        Thread.interrupted();
        // and: invoke the method under test
        iu.unmaskInterruptFlag();
        // then: the thread must be interrupted again and no error logged
        assertTrue(Thread.currentThread().isInterrupted(), "unmaskInterruptFlag should re‑interrupt the thread when it was previously interrupted");
        assertFalse(iu.hasError(), "addError must not be called on successful interrupt");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unmaskInterruptFlag_whenInterruptThrowsSecurityException_logsError() {
        // given: thread is interrupted before constructing the util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "pre‑condition: thread must be interrupted before constructing InterruptUtil");
        // Install a SecurityManager that denies interrupting the current thread
        SecurityManager originalSm = System.getSecurityManager();
        SecurityManager denyingSm = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkAccess(Thread t) {
                // Throw SecurityException when the current thread is asked to be interrupted
                if (t == Thread.currentThread()) {
                    throw new SecurityException("interrupt not allowed");
                }
            }
        };
        try {
            // The call to setSecurityManager may throw UnsupportedOperationException on newer JDKs.
            // If that happens we simply skip this test – the rest of the suite still validates
            // the normal behaviour of InterruptUtil.
            try {
                System.setSecurityManager(denyingSm);
            } catch (UnsupportedOperationException e) {
                // SecurityManager not supported in this runtime – skip the test.
                return;
            }
            // when: create util (records true) and clear the flag
            TestInterruptUtil iu = new TestInterruptUtil(mockContext);
            // clear flag
            Thread.interrupted();
            // and: invoke the method – it should catch the SecurityException
            iu.unmaskInterruptFlag();
            // then: addError must have been called with the expected message and exception
            assertTrue(iu.hasError(), "addError should be invoked when interrupt throws SecurityException");
            assertEquals("Failed to interrupt current thread", iu.getErrorMessage(), "Error message must match the one defined in InterruptUtil");
            assertNotNull(iu.getErrorThrowable(), "Throwable passed to addError must not be null");
            assertTrue(iu.getErrorThrowable() instanceof SecurityException, "Throwable must be a SecurityException");
        } finally {
            // restore original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(originalSm);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unmaskInterruptFlag_whenThreadAlreadyInterrupted_noAdditionalEffect() {
        // given: thread is interrupted before constructing the util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "pre‑condition: thread must be interrupted before constructing InterruptUtil");
        // when: create util (records true) – do NOT clear the flag this time
        TestInterruptUtil iu = new TestInterruptUtil(mockContext);
        // and: invoke the method under test
        iu.unmaskInterruptFlag();
        // then: interrupt flag must remain true and no error logged
        assertTrue(Thread.currentThread().isInterrupted(), "Thread should stay interrupted after unmaskInterruptFlag when it was already set");
        assertFalse(iu.hasError(), "addError must not be called when the thread is already interrupted");
    }
}
