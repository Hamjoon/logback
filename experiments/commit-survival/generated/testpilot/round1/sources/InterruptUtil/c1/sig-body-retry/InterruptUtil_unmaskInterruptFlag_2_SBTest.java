package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link InterruptUtil#unmaskInterruptFlag()}.
 *
 * The original test failed because {@link InterruptUtil} does not have a
 * no‑arg constructor – it requires a {@link ch.qos.logback.core.Context}
 * instance.  We provide a concrete {@link ContextBase} implementation,
 * which satisfies the constructor contract.
 */
public class InterruptUtil_unmaskInterruptFlag_2_SBTest {

    @Test
    public void testUnmaskInterruptFlag() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a proper InterruptUtil instance (it needs a Context)
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();          // a simple Context implementation
        InterruptUtil util = new InterruptUtil(context); // use the required constructor

        // Access the private 'previouslyInterrupted' field via reflection
        Field flagField = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        flagField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: previouslyInterrupted == true  -> thread should be interrupted
        // -----------------------------------------------------------------
        Thread.interrupted(); // clear any existing interrupt status

        // Set the flag to true
        flagField.setBoolean(util, true);

        // Invoke the method under test
        util.unmaskInterruptFlag();

        // The current thread must now have its interrupt status set
        assertTrue(
                "Thread should be interrupted when previouslyInterrupted is true",
                Thread.interrupted() // also clears the flag for the next scenario
        );

        // -----------------------------------------------------------------
        // Scenario 2: previouslyInterrupted == false -> thread must NOT be interrupted
        // -----------------------------------------------------------------
        Thread.interrupted(); // ensure interrupt status is cleared

        // Set the flag to false
        flagField.setBoolean(util, false);

        // Invoke the method again
        util.unmaskInterruptFlag();

        // The thread must remain non‑interrupted
        assertFalse(
                "Thread should NOT be interrupted when previouslyInterrupted is false",
                Thread.interrupted()
        );
    }
}
