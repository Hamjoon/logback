package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_unmaskInterruptFlag_2_STest {

    @Test
    public void testUnmaskInterruptFlag() {
        // Ensure a clean start: clear any pending interrupt flag.
        Thread.interrupted();

        // -------------------------------------------------
        // Scenario 1: the thread was originally interrupted.
        // -------------------------------------------------
        // 1. Interrupt the current thread.
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted before masking", Thread.currentThread().isInterrupted());

        // 2. Mask the interrupt flag – this should clear the flag and remember the state.
        InterruptUtil interruptUtil = new InterruptUtil();
        interruptUtil.maskInterruptFlag();

        // After masking, the interrupt flag must be cleared.
        assertFalse("Thread interrupt flag must be cleared after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // 3. Unmask – the utility should restore the original interrupt state.
        interruptUtil.unmaskInterruptFlag();

        // The thread must be interrupted again.
        assertTrue("Thread should be re‑interrupted after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());

        // Clean up for the next scenario.
        Thread.interrupted();

        // -------------------------------------------------
        // Scenario 2: the thread was NOT originally interrupted.
        // -------------------------------------------------
        // 1. Ensure the thread is not interrupted.
        assertFalse("Thread must start non‑interrupted for second scenario", Thread.currentThread().isInterrupted());

        // 2. Mask the interrupt flag – it should store 'false' and leave the flag cleared.
        InterruptUtil interruptUtil2 = new InterruptUtil();
        interruptUtil2.maskInterruptFlag();

        // The flag should still be clear.
        assertFalse("Thread interrupt flag must remain clear after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // 3. Unmask – since the original state was not interrupted, the flag must stay clear.
        interruptUtil2.unmaskInterruptFlag();

        // Verify that the thread is still not interrupted.
        assertFalse("Thread must remain non‑interrupted after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());
    }
}
