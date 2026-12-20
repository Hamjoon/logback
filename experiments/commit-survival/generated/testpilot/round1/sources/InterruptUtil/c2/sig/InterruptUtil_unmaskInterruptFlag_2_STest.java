// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// ch.qos.logback.core.util.InterruptUtil
// public void unmaskInterruptFlag()
public class InterruptUtil_unmaskInterruptFlag_2_STest {

    @Test
    public void testUnmaskInterruptFlag() {
        // Ensure no leftover interrupt status from previous tests
        Thread.interrupted();

        // 1. Set the interrupt flag on the current thread
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // 2. Mask (clear) the flag – this records that it was set
        InterruptUtil.maskInterruptFlag();

        // After masking the flag must be cleared
        assertFalse(Thread.currentThread().isInterrupted());

        // 3. Unmask should restore the original interrupt status
        InterruptUtil.unmaskInterruptFlag();

        // Verify that the interrupt flag is back on
        assertTrue(Thread.currentThread().isInterrupted());

        // Clean up: clear the flag for any subsequent tests
        Thread.interrupted();
    }
}
