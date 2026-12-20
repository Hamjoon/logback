package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

@ExtendWith(MockitoExtension.class)
class InterruptUtil_maskInterruptFlag_Test {

    @Mock
    Context // Mockito will provide a dummy Context instance
    mockContext;

    /* --------------------------------------------------------------------- */
    private static final class MaskFlagScenario {

        final boolean previouslyInterrupted;

        final boolean threadInitiallyInterrupted;

        final boolean expectedThreadInterruptedAfterCall;

        final String description;

        MaskFlagScenario(boolean previouslyInterrupted, boolean threadInitiallyInterrupted, boolean expectedThreadInterruptedAfterCall, String description) {
            this.previouslyInterrupted = previouslyInterrupted;
            this.threadInitiallyInterrupted = threadInitiallyInterrupted;
            this.expectedThreadInterruptedAfterCall = expectedThreadInterruptedAfterCall;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Ensure that any interrupt flag set on the test thread is cleared after each test
     * to avoid side‑effects on subsequent tests.
     */
    @AfterEach
    void teardownAfterEach() {
        // Thread.interrupted() clears the flag and returns its previous state.
        // Calling it here guarantees a clean state for the next test.
        Thread.interrupted();
    }

    /* --------------------------------------------------------------------- */
    private static Stream<MaskFlagScenario> maskFlagScenarios() {
        return Stream.of(// previouslyInterrupted = true, thread initially interrupted
        new MaskFlagScenario(true, true, false, "previouslyInterrupted == true & thread initially interrupted → flag cleared"), // previouslyInterrupted = true, thread initially NOT interrupted
        new MaskFlagScenario(true, false, false, "previouslyInterrupted == true & thread initially clear → flag remains clear"), // previouslyInterrupted = false, thread initially interrupted
        new MaskFlagScenario(false, true, true, "previouslyInterrupted == false & thread initially interrupted → flag stays set"), // previouslyInterrupted = false, thread initially NOT interrupted
        new MaskFlagScenario(false, false, false, "previouslyInterrupted == false & thread initially clear → flag stays clear"));
    }

    @Test
    @DisplayName("maskInterruptFlag clears the interrupt flag when it was previously set")
    void testMaskInterruptFlagWhenPreviouslyInterruptedClearsFlag() {
        // Arrange: set the interrupt flag on the current thread before constructing
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted before constructing InterruptUtil");
        InterruptUtil interruptUtil = new InterruptUtil(mockContext);
        // Act: invoke the method under test
        interruptUtil.maskInterruptFlag();
        // Assert: the interrupt flag must have been cleared
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should be cleared after maskInterruptFlag() when it was previously set");
    }

    @Test
    @DisplayName("maskInterruptFlag leaves the interrupt flag untouched when it was not previously set")
    void testMaskInterruptFlagWhenNotPreviouslyInterruptedLeavesFlagIntact() {
        // Arrange: ensure the thread is *not* interrupted
        // clears any stray flag
        Thread.interrupted();
        assertFalse(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must NOT be interrupted before constructing InterruptUtil");
        InterruptUtil interruptUtil = new InterruptUtil(mockContext);
        // Act: invoke the method under test
        interruptUtil.maskInterruptFlag();
        // Assert: the interrupt flag should still be false
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should remain clear after maskInterruptFlag() when it was not previously set");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("maskFlagScenarios")
    @DisplayName("maskInterruptFlag respects previouslyInterrupted flag and thread state")
    void testMaskInterruptFlagVariations(MaskFlagScenario scenario) throws Exception {
        // -----------------------------------------------------------------
        // Arrange: set the thread interrupt flag according to the scenario
        // -----------------------------------------------------------------
        if (scenario.threadInitiallyInterrupted) {
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted for this scenario");
        } else {
            Thread.interrupted();
            assertFalse(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must NOT be interrupted for this scenario");
        }
        // -----------------------------------------------------------------
        // Construct InterruptUtil with the desired previouslyInterrupted value.
        // -----------------------------------------------------------------
        InterruptUtil interruptUtil = new InterruptUtil(mockContext);
        // If the scenario requires a different previouslyInterrupted value, adjust via reflection.
        if (scenario.previouslyInterrupted != interruptUtil.previouslyInterrupted) {
            Field field = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
            field.setAccessible(true);
            field.setBoolean(interruptUtil, scenario.previouslyInterrupted);
        }
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        interruptUtil.maskInterruptFlag();
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        boolean finalStatus = Thread.currentThread().isInterrupted();
        assertEquals(scenario.expectedThreadInterruptedAfterCall, finalStatus, "After maskInterruptFlag(): " + scenario.description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("maskInterruptFlag only clears flag of calling thread, other thread unchanged")
    void testMaskInterruptFlagOtherThreadUnaffected() throws Exception {
        // Arrange: secondary thread that will be interrupted
        CountDownLatch threadReady = new CountDownLatch(1);
        CountDownLatch testDone = new CountDownLatch(1);
        Thread otherThread = new Thread(() -> {
            // set its interrupt flag
            Thread.currentThread().interrupt();
            // signal ready
            threadReady.countDown();
            // Wait without using an interrupt‑clearing method.
            // Loop while testDone has not been counted down, parking briefly each iteration.
            while (testDone.getCount() > 0) {
                // ~10 ms
                LockSupport.parkNanos(10_000_000L);
            }
        }, "other-thread");
        otherThread.start();
        // Ensure the secondary thread has set its flag
        assertTrue(threadReady.await(1, TimeUnit.SECONDS), "Other thread did not start in time");
        // Main thread must be interrupted so that previouslyInterrupted = true
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: main thread must be interrupted");
        InterruptUtil interruptUtil = new InterruptUtil(mockContext);
        // Act: maskInterruptFlag on main thread
        interruptUtil.maskInterruptFlag();
        // Capture the interrupt status of the other thread *before* we signal it to finish.
        boolean otherThreadInterruptedBeforeJoin = otherThread.isInterrupted();
        // Signal the other thread to finish and wait a short time (it may terminate)
        testDone.countDown();
        otherThread.join(1000);
        // Assert: main thread flag cleared, other thread flag remained set at the time of capture
        assertFalse(Thread.currentThread().isInterrupted(), "Main thread flag should be cleared after maskInterruptFlag()");
        assertTrue(otherThreadInterruptedBeforeJoin, "Interrupt flag of other thread must remain set");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("maskInterruptFlag propagates SecurityException from SecurityManager")
    void testMaskInterruptFlagSecurityManagerException() throws Exception {
        // Arrange: install a SecurityManager that throws on checkAccess(Thread)
        SecurityManager originalSm = System.getSecurityManager();
        SecurityManager throwingSm = new SecurityManager() {

            @Override
            public void checkAccess(Thread t) {
                throw new SecurityException("Access denied by test SecurityManager");
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        };
        try {
            // Attempt to install the custom SecurityManager.
            // On recent JDKs this may throw UnsupportedOperationException.
            try {
                System.setSecurityManager(throwingSm);
            } catch (UnsupportedOperationException e) {
                // The runtime does not allow installing a SecurityManager.
                // In that environment we cannot exercise the code path that
                // throws the exception, so we simply exit the test successfully.
                return;
            }
            // Ensure previouslyInterrupted = true so that maskInterruptFlag will call Thread.interrupted()
            Thread.currentThread().interrupt();
            InterruptUtil interruptUtil = new InterruptUtil(mockContext);
            // Act & Assert: the call must throw SecurityException
            SecurityException ex = assertThrows(SecurityException.class, interruptUtil::maskInterruptFlag, "Expected SecurityException to be propagated");
            assertEquals("Access denied by test SecurityManager", ex.getMessage());
        } finally {
            // Restore original SecurityManager to avoid affecting other tests
            System.setSecurityManager(originalSm);
        }
    }
}
