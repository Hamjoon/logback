package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_unmaskInterruptFlag_2_STest {

    @Test
    public void testUnmaskInterruptFlag() {
        // Ensure a clean state before the test
        Thread.interrupted(); // clears any existing interrupt status

        // 1. When no interrupt flag is set, unmaskInterruptFlag should leave the thread uninterrupted
        new InterruptUtil().unmaskInterruptFlag();
        assertFalse("Thread should not be interrupted when no flag was set",
                Thread.currentThread().isInterrupted());

        // 2. When the interrupt flag is set, unmaskInterruptFlag should preserve the interrupt status
        Thread.currentThread().interrupt(); // set the interrupt flag
        assertTrue("Thread should be interrupted before calling unmaskInterruptFlag",
                Thread.currentThread().isInterrupted());

        new InterruptUtil().unmaskInterruptFlag();

        // After calling unmaskInterruptFlag the interrupt status must still be true
        assertTrue("Thread should remain interrupted after unmaskInterruptFlag",
                Thread.currentThread().isInterrupted());

        // Clean up for any subsequent tests
        Thread.interrupted(); // clear the flag
    }
}
