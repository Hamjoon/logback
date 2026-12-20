package ch.qos.logback.core.util;

import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InterruptUtil_unmaskInterruptFlag_2_SBTest {

    @Test
    public void testUnmaskInterruptFlag() throws Exception {
        // Create the utility instance
        InterruptUtil util = new InterruptUtil();

        // Access the private 'previouslyInterrupted' field via reflection
        Field flagField = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        flagField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: previouslyInterrupted == true  -> thread should be interrupted
        // -----------------------------------------------------------------
        // Ensure the current thread is not already interrupted
        Thread.interrupted(); // clears any existing interrupt status

        // Set the flag to true
        flagField.setBoolean(util, true);

        // Invoke the method under test
        util.unmaskInterruptFlag();

        // The current thread must now have its interrupt status set
        assertTrue("Thread should be interrupted when previouslyInterrupted is true",
                Thread.interrupted()); // also clears the flag for the next scenario

        // -----------------------------------------------------------------
        // Scenario 2: previouslyInterrupted == false -> thread must NOT be interrupted
        // -----------------------------------------------------------------
        // Ensure the interrupt status is cleared before the second check
        Thread.interrupted();

        // Set the flag to false
        flagField.setBoolean(util, false);

        // Invoke the method again
        util.unmaskInterruptFlag();

        // The thread must remain non‑interrupted
        assertFalse("Thread should NOT be interrupted when previouslyInterrupted is false",
                Thread.interrupted());
    }
}
