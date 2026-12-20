package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() {
        // Ensure a clean state before the test starts
        Thread.interrupted(); // clears any pending interrupt flag

        // -------------------------------------------------
        // 1. No interrupt set – maskInterruptFlag should leave the thread non‑interrupted.
        // -------------------------------------------------
        InterruptUtil util = new InterruptUtil();
        util.maskInterruptFlag(); // should do nothing when no interrupt is pending
        assertFalse("Thread should remain non‑interrupted after maskInterruptFlag() when no interrupt was set",
                Thread.currentThread().isInterrupted());

        // -------------------------------------------------
        // 2. Interrupt the current thread – maskInterruptFlag should clear the interrupt flag.
        // -------------------------------------------------
        Thread.currentThread().interrupt();               // set the flag
        assertTrue("Thread should be interrupted before calling maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        util.maskInterruptFlag(); // should clear the flag
        assertFalse("Interrupt flag must be cleared after maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        // Clean up any residual interrupt state (defensive)
        Thread.interrupted();
    }
}
