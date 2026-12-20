package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Fixed test for {@link InterruptUtil#maskInterruptFlag()} and {@link InterruptUtil#unmaskInterruptFlag()}.
 * The original test attempted to call these methods as static, but they are instance methods.
 */
public class InterruptUtil_unmaskInterruptFlag_2_STest {

    @Test
    public void testUnmaskInterruptFlag() throws Exception {
        // Booleans to capture the state observed inside the worker thread
        final AtomicBoolean afterMaskInterrupted = new AtomicBoolean();
        final AtomicBoolean afterUnmaskInterrupted = new AtomicBoolean();
        final AtomicBoolean afterMaskNoInterrupt = new AtomicBoolean();
        final AtomicBoolean afterUnmaskNoInterrupt = new AtomicBoolean();

        Thread worker = new Thread(() -> {
            // Create a single instance of InterruptUtil for this thread
            InterruptUtil interruptUtil = new InterruptUtil();

            // -------------------------------------------------
            // Scenario 1: the thread is initially interrupted
            // -------------------------------------------------
            Thread.currentThread().interrupt();               // set interrupt flag
            assertTrue(Thread.currentThread().isInterrupted());

            interruptUtil.maskInterruptFlag();                // mask (clears flag, remembers state)

            // after masking the flag must be cleared
            afterMaskInterrupted.set(Thread.currentThread().isInterrupted());

            interruptUtil.unmaskInterruptFlag();              // unmask (restores previous state)

            // after unmasking the flag must be restored
            afterUnmaskInterrupted.set(Thread.currentThread().isInterrupted());

            // -------------------------------------------------
            // Scenario 2: the thread is NOT interrupted
            // -------------------------------------------------
            // clear any pending interrupt flag
            Thread.interrupted();

            interruptUtil.maskInterruptFlag();                // mask when no interrupt

            // flag should stay cleared
            afterMaskNoInterrupt.set(Thread.currentThread().isInterrupted());

            interruptUtil.unmaskInterruptFlag();              // unmask should not set it

            // flag must remain cleared
            afterUnmaskNoInterrupt.set(Thread.currentThread().isInterrupted());
        });

        worker.start();
        worker.join();

        // Assertions for scenario 1
        assertFalse("Interrupt flag should be cleared after maskInterruptFlag()", afterMaskInterrupted.get());
        assertTrue("Interrupt flag should be restored after unmaskInterruptFlag()", afterUnmaskInterrupted.get());

        // Assertions for scenario 2
        assertFalse("Interrupt flag should stay cleared after maskInterruptFlag() when it was not set", afterMaskNoInterrupt.get());
        assertFalse("Interrupt flag should remain cleared after unmaskInterruptFlag() when it was not set", afterUnmaskNoInterrupt.get());
    }
}
