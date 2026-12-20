package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InterruptUtil#unmaskInterruptFlag()}.
 * The test verifies both the “no‑previous‑interrupt” and the “previous‑interrupt” paths.
 */
public class InterruptUtil_unmaskInterruptFlag_2_SBTest {

    @Test
    public void testUnmaskInterruptFlag() {
        // -----------------------------------------------------------------
        // Prepare a mocked Context required by the InterruptUtil constructor.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        InterruptUtil util = new InterruptUtil(mockContext);

        // -----------------------------------------------------------------
        // 1. When no interrupt was previously recorded, unmaskInterruptFlag()
        //    must leave the thread's interrupt status unchanged (i.e. cleared).
        // -----------------------------------------------------------------
        Thread.interrupted(); // clears any pending interrupt flag
        assertFalse("Pre‑condition: thread must not be interrupted",
                Thread.currentThread().isInterrupted());

        util.unmaskInterruptFlag();
        assertFalse("Thread should remain non‑interrupted when no prior interrupt was recorded",
                Thread.currentThread().isInterrupted());

        // -----------------------------------------------------------------
        // 2. Simulate a prior interrupt, mask it, then unmask and verify the flag is restored.
        // -----------------------------------------------------------------
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted after explicit interrupt()",
                Thread.currentThread().isInterrupted());

        util.maskInterruptFlag();
        assertFalse("Interrupt flag must be cleared after maskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        util.unmaskInterruptFlag();
        assertTrue("Thread must be re‑interrupted after unmaskInterruptFlag()",
                Thread.currentThread().isInterrupted());

        // Clean up: clear the interrupt flag for any subsequent tests.
        Thread.interrupted();
    }
}
