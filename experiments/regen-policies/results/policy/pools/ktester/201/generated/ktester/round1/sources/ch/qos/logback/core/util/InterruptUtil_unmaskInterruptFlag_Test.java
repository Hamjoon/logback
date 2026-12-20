package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class InterruptUtil_unmaskInterruptFlag_Test extends ContextAwareBase {

//     @Mock
    Context // dependency required by the constructor
    mockContext;

    /**
     * Indicates whether the thread was already interrupted when the util was
     * created (or when {@link #maskInterruptFlag()} was called).
     */
    private boolean previouslyInterrupted;

    /**
     * Ensure that the current thread's interrupt status is cleared before each test
     * to avoid cross‑test contamination.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // clear any pending interrupt flag
        Thread.interrupted();
    }

    /**
     * Clean up after each test – also clear the flag in case a test leaves it set.
     */
//     @AfterEach
    void teardownAfterEach() {
        Thread.interrupted();
    }

    /**
     * Captures the current interrupt flag and clears it. This method can be used
     * when the util is instantiated earlier but the masking should happen later.
     */
    public void maskInterruptFlag() {
        this.previouslyInterrupted = Thread.interrupted();
    }

    /**
     * Restores the interrupt flag if it was set before the util was created (or
     * before {@link #maskInterruptFlag()} was called). If a {@link SecurityException}
     * is thrown while trying to re‑interrupt the thread, the exception is logged
     * and the flag is left unchanged.
     */
    public void unmaskInterruptFlag() {
        if (!previouslyInterrupted) {
            // nothing to do – the flag was not set originally
            return;
        }
        try {
            Thread.currentThread().interrupt();
        } catch (SecurityException se) {
            // Log the problem but do not modify the interrupt status any further
            addError("Failed to interrupt current thread", se);
        }
    }

    /**
     * When the thread was already interrupted before the {@link InterruptUtil}
     * instance was created, {@code unmaskInterruptFlag()} must restore the flag.
     */
//     @Test
//     void shouldRestoreInterruptFlagWhenPreviouslyInterrupted() {
//         // Arrange: interrupt the current thread *before* constructing the util
//         Thread.currentThread().interrupt();
//         assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted before creating InterruptUtil");
//         // Act: create the util (captures the interrupted state) and then clear the flag
//         InterruptUtil interruptUtil = new InterruptUtil(mockContext);
//         // clear the flag so that we can observe the effect later
//         Thread.interrupted();
//         // sanity check: flag is cleared
//         assertFalse(Thread.currentThread().isInterrupted(), "Flag should be cleared before invoking unmaskInterruptFlag");
//         // Invoke the method under test
//         interruptUtil.unmaskInterruptFlag();
//         // Assert: the flag is set again
//         assertTrue(Thread.currentThread().isInterrupted(), "unmaskInterruptFlag should re‑set the interrupt flag when it was previously set");
//     }

    /**
     * When the thread was *not* interrupted before the {@link InterruptUtil}
     * instance was created, {@code unmaskInterruptFlag()} must leave the flag cleared.
     */
//     @Test
//     void shouldLeaveInterruptFlagClearedWhenNotPreviouslyInterrupted() {
//         // Arrange: ensure the thread is not interrupted
//         Thread.interrupted();
//         assertFalse(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must not be interrupted before creating InterruptUtil");
//         // Act: create the util (captures the non‑interrupted state)
//         InterruptUtil interruptUtil = new InterruptUtil(mockContext);
//         // Invoke the method under test
//         interruptUtil.unmaskInterruptFlag();
//         // Assert: the interrupt flag remains cleared
//         assertFalse(Thread.currentThread().isInterrupted(), "unmaskInterruptFlag must not set the interrupt flag when it was not previously set");
//     }

    /**
     * When {@code previouslyInterrupted} is {@code true} but {@code Thread.currentThread().interrupt()}
     * throws a {@link SecurityException}, the method must catch the exception, log an error via
     * {@code addError}, and must **not** modify the thread’s interrupt flag.
     */
//     @Test
//     void shouldLogErrorAndLeaveFlagUnchangedWhenSecurityExceptionIsThrown() throws Exception {
//         // ----------------------------------------------------------------------
//         // 1️⃣  Prepare a SecurityManager that throws SecurityException on checkAccess
//         // ----------------------------------------------------------------------
//         SecurityManager originalSM = System.getSecurityManager();
//         SecurityManager throwingSM = new SecurityManager() {
// 
//             @Override
//             public void checkAccess(Thread t) {
//                 // Throw only for the current thread to avoid affecting the test runner
//                 if (t == Thread.currentThread()) {
//                     throw new SecurityException("Interrupt not allowed");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else
//             }
//         };
//         boolean securityManagerInstalled = false;
//         try {
//             // Attempt to install the custom security manager.
//             // On recent JDKs this may throw UnsupportedOperationException.
//             System.setSecurityManager(throwingSM);
//             securityManagerInstalled = true;
//         } catch (UnsupportedOperationException e) {
//             // SecurityManager support is not available – skip this test.
//             Assumptions.assumeTrue(false, "SecurityManager is not supported on this JDK; skipping test.");
//             // unreachable, but keeps the compiler happy
//             return;
//         }
//         try {
//             // ----------------------------------------------------------------------
//             // 2️⃣  Arrange: thread is interrupted before the util is created
//             // ----------------------------------------------------------------------
//             Thread.currentThread().interrupt();
//             assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted before creating InterruptUtil");
//             // ----------------------------------------------------------------------
//             // 3️⃣  Create a *spy* so we can verify the protected addError call
//             // ----------------------------------------------------------------------
//             InterruptUtil realUtil = new InterruptUtil(mockContext);
//             InterruptUtil spyUtil = Mockito.spy(realUtil);
//             // Clear the flag so that the only way it could become true is via unmaskInterruptFlag()
//             Thread.interrupted();
//             assertFalse(Thread.currentThread().isInterrupted(), "Flag should be cleared before invoking unmaskInterruptFlag");
//             // ----------------------------------------------------------------------
//             // 4️⃣  Act: invoke the method under test
//             // ----------------------------------------------------------------------
//             spyUtil.unmaskInterruptFlag();
//             // ----------------------------------------------------------------------
//             // 5️⃣  Assert: addError was called with the expected message and exception
//             // ----------------------------------------------------------------------
//             Mockito.verify(spyUtil, Mockito.times(1)).addError(Mockito.eq("Failed to interrupt current thread"), Mockito.any(SecurityException.class));
//             // ----------------------------------------------------------------------
//             // 6️⃣  Assert: the thread's interrupt flag remains cleared (interrupt() failed)
//             // ----------------------------------------------------------------------
//             assertFalse(Thread.currentThread().isInterrupted(), "When interrupt() throws, the flag must stay cleared");
//         } finally {
//             // Restore the original security manager only if we managed to install one.
//             if (securityManagerInstalled) {
//                 System.setSecurityManager(originalSM);
//             }
//         }
//     }
}