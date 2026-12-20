import ch.qos.logback.core.Context;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterruptUtil_unmaskInterruptFlag_Test {

    /**
     * Holds the original JVM security manager so it can be restored after the suite.
     */
    private static SecurityManager originalSecurityManager;

    // injected by MockitoExtension
    @Mock
    Context mockContext;

    // real instance
//     private InterruptUtil interruptUtil;

    // spy used to verify calls to addError
//     private InterruptUtil spyUtil;

//     class FaultyInterruptUtil extends InterruptUtil {

        FaultyInterruptUtil(Context ctx) {
            super(ctx);
        }

//         @Override
//         public void addError(String msg, Throwable t) {
//             throw new IllegalStateException("addError failure");
//         }
    }

    /**
     * A subclass that forces {@code addError} to throw an exception.
     */
//     class FaultyInterruptUtil extends InterruptUtil {

        FaultyInterruptUtil(Context ctx) {
            super(ctx);
        }

        @Override
        public void addError(String msg, Throwable t) {
            throw new IllegalStateException("addError failure");
        }
    }

//     class FaultyInterruptUtil extends InterruptUtil {

        FaultyInterruptUtil(Context ctx) {
            super(ctx);
        }

        @Override
        public void addError(String msg, Throwable t) {
            throw new IllegalStateException("addError failure");
        }
    }

    /**
     * A subclass that forces {@code addError} to throw an exception.
     */
    @BeforeAll
    static void setupBeforeAll() {
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the current thread starts each test without an interrupt flag.
        Thread.interrupted();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any interrupt flag that a test might have left set.
        Thread.interrupted();
        // Reset any custom security manager that a test installed.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager, ensuring we do not affect other tests.
        System.setSecurityManager(originalSecurityManager);
    }

//     @Test
//     void unmaskInterruptFlag_whenPreviouslyInterrupted_setsInterrupt() {
//         // GIVEN – the current thread is interrupted before the util is built
//         // set flag
//         Thread.currentThread().interrupt();
//         // captures the flag
//         interruptUtil = new InterruptUtil(mockContext);
//         // clear it so we can observe the effect of unmask
//         Thread.interrupted();
//         spyUtil = spy(interruptUtil);
//         // WHEN
//         spyUtil.unmaskInterruptFlag();
//         // THEN – the thread must be re‑interrupted and no error logged
//         assertTrue(Thread.currentThread().isInterrupted(), "Thread should be interrupted after unmaskInterruptFlag when previouslyInterrupted is true");
//         verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void unmaskInterruptFlag_whenNotPreviouslyInterrupted_doesNothing() {
//         // GIVEN – the thread is *not* interrupted when the util is created
//         // guarantee cleared
//         Thread.interrupted();
//         interruptUtil = new InterruptUtil(mockContext);
//         spyUtil = spy(interruptUtil);
//         // WHEN
//         spyUtil.unmaskInterruptFlag();
//         // THEN – the interrupt flag stays cleared and no error logged
//         assertFalse(Thread.currentThread().isInterrupted(), "Thread should remain not interrupted when previouslyInterrupted is false");
//         verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void unmaskInterruptFlag_whenSecurityException_logsError() {
//         // GIVEN – a security manager that forbids interrupting the thread
//         // set flag so previouslyInterrupted = true
//         Thread.currentThread().interrupt();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkAccess(Thread t) {
//                 // The JDK checks this method inside Thread.interrupt()
//                 throw new SecurityException("interrupt not allowed");
//             }
//         });
//         interruptUtil = new InterruptUtil(mockContext);
//         // clear flag; unmask will attempt interrupt
//         Thread.interrupted();
//         spyUtil = spy(interruptUtil);
//         // WHEN
//         spyUtil.unmaskInterruptFlag();
//         // THEN – addError must be invoked and the interrupt flag must stay cleared
//         verify(spyUtil, times(1)).addError(eq("Failed to interrupt current thread"), any(SecurityException.class));
//         assertFalse(Thread.currentThread().isInterrupted(), "Thread should not be interrupted when SecurityException is thrown");
//     }

//     @Test
//     void unmaskInterruptFlag_whenPreviouslyInterrupted_threadAlreadyInterrupted_noError() {
//         // GIVEN – thread is interrupted before construction *and* remains interrupted after construction.
//         // previouslyInterrupted = true
//         Thread.currentThread().interrupt();
//         // captures flag (still set)
//         interruptUtil = new InterruptUtil(mockContext);
//         // Do NOT clear the flag – we want it to stay true before calling unmask.
//         spyUtil = spy(interruptUtil);
//         // WHEN
//         spyUtil.unmaskInterruptFlag();
//         // THEN – the flag stays true and no error is logged.
//         assertTrue(Thread.currentThread().isInterrupted(), "Thread should remain interrupted after unmaskInterruptFlag when it was already set");
//         verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void unmaskInterruptFlag_whenPreviouslyInterruptedFalse_andSecurityManager_noError() {
//         // GIVEN – previouslyInterrupted = false but a restrictive SecurityManager is present.
//         // Ensure thread is *not* interrupted before construction.
//         Thread.interrupted();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkAccess(Thread t) {
//                 throw new SecurityException("interrupt not allowed");
//             }
//         });
//         interruptUtil = new InterruptUtil(mockContext);
//         spyUtil = spy(interruptUtil);
//         // WHEN
//         spyUtil.unmaskInterruptFlag();
//         // THEN – no error is logged and interrupt flag stays false.
//         verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
//         assertFalse(Thread.currentThread().isInterrupted(), "Thread should remain not interrupted when previouslyInterrupted is false even with a SecurityManager");
//     }

//     @Test
//     void unmaskInterruptFlag_idempotentMultipleCalls() {
//         // GIVEN – previouslyInterrupted = true
//         Thread.currentThread().interrupt();
//         interruptUtil = new InterruptUtil(mockContext);
//         // clear flag so we can observe the first call
//         Thread.interrupted();
//         spyUtil = spy(interruptUtil);
//         // WHEN – first call
//         spyUtil.unmaskInterruptFlag();
//         // THEN – flag should be true after first call
//         assertTrue(Thread.currentThread().isInterrupted(), "Thread should be interrupted after the first unmaskInterruptFlag call");
//         // WHEN – second call (idempotent)
//         // clear flag to see effect of second call
//         Thread.interrupted();
//         spyUtil.unmaskInterruptFlag();
//         // THEN – flag should be true again and no additional errors logged
//         assertTrue(Thread.currentThread().isInterrupted(), "Thread should be interrupted after the second unmaskInterruptFlag call");
//         verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void unmaskInterruptFlag_whenAddErrorThrowsRuntimeException_propagates() {
//         // GIVEN – a SecurityManager that throws SecurityException and an
//         // InterruptUtil subclass whose addError throws IllegalStateException.
//         // set flag → previouslyInterrupted = true
//         Thread.currentThread().interrupt();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkAccess(Thread t) {
//                 throw new SecurityException("interrupt not allowed");
//             }
//         });
//         class FaultyInterruptUtil extends InterruptUtil {
// 
//             FaultyInterruptUtil(Context ctx) {
//                 super(ctx);
//             }
// 
//             @Override
//             public void addError(String msg, Throwable t) {
//                 throw new IllegalStateException("addError failure");
//             }
//         }
//         InterruptUtil faultyUtil = new FaultyInterruptUtil(mockContext);
//         // clear flag – we expect the call to attempt interrupt and fail
//         Thread.interrupted();
//         // WHEN – invoke unmaskInterruptFlag and expect IllegalStateException
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, faultyUtil::unmaskInterruptFlag, "addError's IllegalStateException should propagate");
//         // THEN – verify the exception message and that the interrupt flag stayed cleared.
//         assertEquals("addError failure", thrown.getMessage());
//         assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag should remain cleared after the exception");
//     }
}