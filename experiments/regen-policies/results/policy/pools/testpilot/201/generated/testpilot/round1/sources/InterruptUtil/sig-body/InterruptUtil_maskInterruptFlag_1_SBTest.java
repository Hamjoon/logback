package ch.qos.logback.core.util;

import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_SBTest {

    @Test
    public void testMaskInterruptFlag() {
        // Ensure the current thread starts without an interrupt flag
        Thread.interrupted(); // clears any pending interrupt

        // 1. When the thread is NOT interrupted, maskInterruptFlag should leave it non‑interrupted
        assertFalse("Thread should not be interrupted before the call", Thread.currentThread().isInterrupted());
        InterruptUtil.maskInterruptFlag();
        assertFalse("Thread should remain non‑interrupted after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // 2. When the thread IS interrupted, maskInterruptFlag should clear the flag
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted before the call", Thread.currentThread().isInterrupted());

        InterruptUtil.maskInterruptFlag();

        // After masking, the interrupt status must be cleared
        assertFalse("Thread interrupt flag should be cleared by maskInterruptFlag()", Thread.currentThread().isInterrupted());
    }
}
