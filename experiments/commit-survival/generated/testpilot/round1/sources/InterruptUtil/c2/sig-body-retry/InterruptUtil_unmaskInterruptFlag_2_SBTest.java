package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class InterruptUtil_unmaskInterruptFlag_2_SBTest {

    @Test
    public void testUnmaskInterruptFlag() throws Exception {
        // InterruptUtil requires a Context instance; use a simple implementation.
        Context context = new ContextBase();
        InterruptUtil util = new InterruptUtil(context);

        // Ensure the current thread starts in a non‑interrupted state.
        Thread.interrupted(); // clears any pending interrupt flag

        // Use reflection to set the private field `previouslyInterrupted` to true.
        Field flagField = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        flagField.setAccessible(true);
        flagField.setBoolean(util, true);

        // Invoke the method under test.
        util.unmaskInterruptFlag();

        // The current thread should now be marked as interrupted.
        assertTrue("Thread should be interrupted when previouslyInterrupted is true",
                Thread.currentThread().isInterrupted());

        // Clean up: clear the interrupt status for the remainder of the test run.
        Thread.interrupted();

        // Verify the opposite case: when previouslyInterrupted is false,
        // unmaskInterruptFlag must NOT set the interrupt flag.
        flagField.setBoolean(util, false);
        util.unmaskInterruptFlag();
        assertFalse("Thread should NOT be interrupted when previouslyInterrupted is false",
                Thread.currentThread().isInterrupted());
    }
}
