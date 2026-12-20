package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InterruptUtil#maskInterruptFlag()}.
 *
 * The test verifies that when the internal flag {@code previouslyInterrupted}
 * is {@code true}, the method clears the thread's interrupt status by invoking
 * {@link Thread#interrupted()}.
 */
public class InterruptUtil_maskInterruptFlag_1_SBTest {

    @Test
    public void testMaskInterruptFlag() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: make sure the current thread is not already interrupted,
        // then set the interrupt flag and force the internal state to true.
        // -----------------------------------------------------------------
        Thread current = Thread.currentThread();
        // clear any pending interrupt status
        Thread.interrupted();

        // set the interrupt status on the current thread
        current.interrupt();
        assertTrue("Thread should be interrupted before calling maskInterruptFlag()", current.isInterrupted());

        // create a suitable Context (required by InterruptUtil's constructor)
        Context context = new ContextBase();

        // create an instance of InterruptUtil (the class under test)
        InterruptUtil util = new InterruptUtil(context);

        // use reflection to set the private field `previouslyInterrupted` to true
        Field flagField = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        flagField.setAccessible(true);
        flagField.setBoolean(util, true);

        // -----------------------------------------------------------------
        // Act: invoke the method under test
        // -----------------------------------------------------------------
        util.maskInterruptFlag();

        // -----------------------------------------------------------------
        // Assert: the interrupt status must have been cleared
        // -----------------------------------------------------------------
        assertFalse("Thread interrupt status should be cleared by maskInterruptFlag()", current.isInterrupted());

        // also verify that a subsequent call to Thread.interrupted() returns false
        assertFalse("Thread.interrupted() should now return false", Thread.interrupted());
    }
}
