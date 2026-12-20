package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() {
        Thread current = Thread.currentThread();

        // Ensure the thread starts in a non‑interrupted state
        if (current.isInterrupted()) {
            // clear the flag without throwing InterruptedException
            Thread.interrupted();
        }

        // 1. When the thread is NOT interrupted, maskInterruptFlag should leave it unchanged
        InterruptUtil util = new InterruptUtil();
        util.maskInterruptFlag(); // method returns void
        assertFalse("Thread should remain non‑interrupted after maskInterruptFlag()", current.isInterrupted());

        // 2. When the thread IS interrupted, maskInterruptFlag should clear the flag
        current.interrupt();
        assertTrue("Thread should be interrupted before calling maskInterruptFlag()", current.isInterrupted());

        util.maskInterruptFlag(); // clears the interrupt flag
        assertFalse("Thread interrupt flag should be cleared after maskInterruptFlag()", current.isInterrupted());
    }
}
