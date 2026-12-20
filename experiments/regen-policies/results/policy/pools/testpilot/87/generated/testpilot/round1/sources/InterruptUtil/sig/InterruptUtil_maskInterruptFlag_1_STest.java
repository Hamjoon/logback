package ch.qos.logback.core.util;

import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() {
        // Ensure a clean state before the test starts
        Thread.interrupted(); // clears any pending interrupt flag

        // -------------------------------------------------
        // 1. No interrupt set – maskInterruptFlag should return false
        //    and must leave the thread non‑interrupted.
        // -------------------------------------------------
        boolean notInterrupted = InterruptUtil.maskInterruptFlag();
        assertFalse("maskInterruptFlag() should return false when the thread is not interrupted",
                notInterrupted);
        assertFalse("Thread should remain non‑interrupted after maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        // -------------------------------------------------
        // 2. Interrupt the current thread – maskInterruptFlag should
        //    return true and clear the interrupt flag.
        // -------------------------------------------------
        Thread.currentThread().interrupt();               // set the flag
        assertTrue("Thread should be interrupted before calling maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        boolean wasInterrupted = InterruptUtil.maskInterruptFlag();
        assertTrue("maskInterruptFlag() should return true when the thread was interrupted",
                wasInterrupted);
        assertFalse("Interrupt flag must be cleared after maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        // Clean up any residual interrupt state (defensive)
        Thread.interrupted();
    }
}
