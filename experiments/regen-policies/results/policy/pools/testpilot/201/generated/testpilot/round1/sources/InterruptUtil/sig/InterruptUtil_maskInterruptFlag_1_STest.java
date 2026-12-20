package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() {
        // -------------------------------------------------
        // Scenario 1: thread is NOT interrupted before masking
        // -------------------------------------------------
        // Ensure a clean state
        Thread.interrupted(); // clears any pending interrupt flag
        assertFalse(Thread.currentThread().isInterrupted());

        // Mask the interrupt flag
        Runnable restoreWhenNotInterrupted = InterruptUtil.maskInterruptFlag();

        // The flag should still be clear
        assertFalse(Thread.currentThread().isInterrupted());

        // Restoring should leave the flag clear
        restoreWhenNotInterrupted.run();
        assertFalse(Thread.currentThread().isInterrupted());

        // -------------------------------------------------
        // Scenario 2: thread IS interrupted before masking
        // -------------------------------------------------
        // Set the interrupt flag
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Mask the interrupt flag and capture the restore runnable
        Runnable restoreWhenInterrupted = InterruptUtil.maskInterruptFlag();

        // After masking, the interrupt flag must be cleared
        assertFalse(Thread.currentThread().isInterrupted());

        // Running the restore runnable should re‑set the interrupt flag
        restoreWhenInterrupted.run();
        assertTrue(Thread.currentThread().isInterrupted());

        // Clean up for any subsequent tests
        Thread.interrupted();
    }
}
