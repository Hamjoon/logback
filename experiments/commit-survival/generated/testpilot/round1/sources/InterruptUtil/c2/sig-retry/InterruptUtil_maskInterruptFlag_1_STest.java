package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() {
        // Ensure a clean state: clear any pending interrupt flag on this thread
        Thread.interrupted(); // clears the flag if set

        InterruptUtil interruptUtil = new InterruptUtil();

        // 1. When the thread is NOT interrupted, maskInterruptFlag should simply leave the
        //    interrupt status cleared (no exception should be thrown).
        assertFalse("Thread should not be interrupted before calling maskInterruptFlag",
                Thread.currentThread().isInterrupted());

        // invoke the method (it returns void)
        interruptUtil.maskInterruptFlag();

        // after the call the flag must still be cleared
        assertFalse("Thread should not be interrupted after maskInterruptFlag on a clean thread",
                Thread.currentThread().isInterrupted());

        // 2. When the thread IS interrupted, maskInterruptFlag should clear the interrupt status.
        Thread.currentThread().interrupt(); // set the interrupt flag
        assertTrue("Thread should be interrupted before calling maskInterruptFlag",
                Thread.currentThread().isInterrupted());

        // invoke the method again
        interruptUtil.maskInterruptFlag();

        // after the call the flag must be cleared
        assertFalse("Thread interrupt flag should be cleared after maskInterruptFlag",
                Thread.currentThread().isInterrupted());

        // Clean up: ensure no residual interrupt flag for any subsequent tests
        Thread.interrupted();
    }
}
