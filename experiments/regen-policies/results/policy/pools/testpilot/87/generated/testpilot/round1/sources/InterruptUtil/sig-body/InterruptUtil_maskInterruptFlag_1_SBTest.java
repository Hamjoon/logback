package ch.qos.logback.core.util;

import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_SBTest {

    @Test
    public void testMaskInterruptFlag() {
        // Ensure the thread starts with a cleared interrupt status
        Thread.interrupted(); // clears any pending interrupt flag

        // -------------------------------------------------
        // 1. When the thread is NOT interrupted, maskInterruptFlag()
        //    should leave the interrupt status unchanged (i.e., still false)
        // -------------------------------------------------
        InterruptUtil.maskInterruptFlag();
        assertFalse("Interrupt flag should remain cleared when it was not set",
                Thread.interrupted());

        // -------------------------------------------------
        // 2. When the thread IS interrupted, maskInterruptFlag()
        //    should clear the interrupt status.
        // -------------------------------------------------
        Thread.currentThread().interrupt();               // set interrupt flag
        assertTrue("Interrupt flag should be set before masking",
                Thread.currentThread().isInterrupted());

        InterruptUtil.maskInterruptFlag();                // should clear it

        // After masking, the interrupt flag must be cleared.
        assertFalse("Interrupt flag should be cleared after maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        // Also verify that calling Thread.interrupted() now returns false
        assertFalse("Thread.interrupted() should return false after masking",
                Thread.interrupted());
    }
}
