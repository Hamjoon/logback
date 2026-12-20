package ch.qos.logback.core.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InterruptUtil_unmaskInterruptFlag_2_STest {

    @Test
    public void testUnmaskInterruptFlag() {
        // Ensure no leftover interrupt status from previous tests
        Thread.interrupted();

        // 1. Set the interrupt flag on the current thread
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // 2. Mask (clear) the flag – this records that it was set
        InterruptUtil util = new InterruptUtil();
        util.maskInterruptFlag();

        // After masking the flag must be cleared
        assertFalse(Thread.currentThread().isInterrupted());

        // 3. Unmask should restore the original interrupt status
        util.unmaskInterruptFlag();

        // Verify that the interrupt flag is back on
        assertTrue(Thread.currentThread().isInterrupted());

        // Clean up: clear the flag for any subsequent tests
        Thread.interrupted();
    }
}
