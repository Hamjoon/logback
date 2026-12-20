package ch.qos.logback.core.util;

import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() {
        // Ensure a clean state: clear any pending interrupt flag on this thread
        Thread.interrupted(); // clears the flag if set

        // 1. When the thread is NOT interrupted, maskInterruptFlag should return false
        //    and the interrupt status should remain cleared.
        boolean result = InterruptUtil.maskInterruptFlag();
        assertFalse("maskInterruptFlag should return false when no interrupt is pending", result);
        assertFalse("Thread should not be interrupted after maskInterruptFlag on a clean thread",
                Thread.currentThread().isInterrupted());

        // 2. When the thread IS interrupted, maskInterruptFlag should return true
        //    and clear the interrupt status.
        Thread.currentThread().interrupt(); // set the interrupt flag
        assertTrue("Thread should be interrupted before calling maskInterruptFlag", 
                Thread.currentThread().isInterrupted());

        result = InterruptUtil.maskInterruptFlag();
        assertTrue("maskInterruptFlag should return true when an interrupt was pending", result);
        assertFalse("Thread interrupt flag should be cleared after maskInterruptFlag", 
                Thread.currentThread().isInterrupted());

        // Clean up: ensure no residual interrupt flag for any subsequent tests
        Thread.interrupted();
    }
}
