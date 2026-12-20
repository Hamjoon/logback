package ch.qos.logback.core.util;

import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_SBTest {

    @Test
    public void testMaskInterruptFlag() throws Exception {
        // -------------------------------------------------
        // 1) Thread that is NOT interrupted before the call
        // -------------------------------------------------
        final boolean[] notInterruptedAfterMask = new boolean[1];
        Thread cleanThread = new Thread(() -> {
            // Ensure the thread starts without an interrupt flag
            assertFalse(Thread.currentThread().isInterrupted());

            // Call the method under test (instance method)
            new InterruptUtil().maskInterruptFlag();

            // The interrupt flag should still be clear
            notInterruptedAfterMask[0] = Thread.currentThread().isInterrupted();
        });
        cleanThread.start();
        cleanThread.join();
        assertFalse("Interrupt flag should remain clear when it was not set", notInterruptedAfterMask[0]);

        // -------------------------------------------------
        // 2) Thread that IS interrupted before the call
        // -------------------------------------------------
        final boolean[] interruptedAfterMask = new boolean[1];
        Thread interruptedThread = new Thread(() -> {
            // Set the interrupt flag
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted());

            // Call the method under test – it should clear the flag
            new InterruptUtil().maskInterruptFlag();

            // Capture the state after masking
            interruptedAfterMask[0] = Thread.currentThread().isInterrupted();
        });
        interruptedThread.start();
        interruptedThread.join();
        assertFalse("Interrupt flag should be cleared after maskInterruptFlag()", interruptedAfterMask[0]);
    }
}
