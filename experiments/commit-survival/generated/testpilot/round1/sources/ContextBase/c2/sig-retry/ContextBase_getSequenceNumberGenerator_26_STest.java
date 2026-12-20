package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_26_STest {

    @Test
    public void testGetSequenceNumberGenerator() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the SequenceNumberGenerator
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();

        // Assert: the generator must not be null
        assertNotNull("SequenceNumberGenerator should not be null", generator);

        // The same generator instance should be returned on subsequent calls
        SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
        assertSame("Subsequent calls should return the same generator instance", generator, secondCall);

        // -----------------------------------------------------------------
        // Verify that the generator produces monotonically increasing numbers.
        // The concrete method name may differ between Logback versions, so we
        // obtain it reflectively. If the method is absent we simply skip the
        // numeric checks – the existence of the generator itself is already
        // verified above.
        // -----------------------------------------------------------------
        Method nextSeqMethod;
        try {
            nextSeqMethod = generator.getClass().getMethod("getNextSequenceNumber");
        } catch (NoSuchMethodException e) {
            // Some older Logback versions expose the method as `nextSequenceNumber`.
            nextSeqMethod = generator.getClass().getMethod("nextSequenceNumber");
        }

        // Invoke the method three times and collect the results.
        long first = (Long) nextSeqMethod.invoke(generator);
        long second = (Long) nextSeqMethod.invoke(generator);
        long third = (Long) nextSeqMethod.invoke(generator);

        // The numbers must be strictly increasing.
        assertTrue("Second sequence number should be greater than the first", second > first);
        assertTrue("Third sequence number should be greater than the second", third > second);

        // Typically the generator increments by 1; verify this expectation.
        assertEquals("Sequence numbers should increment by 1", first + 1, second);
        assertEquals("Sequence numbers should increment by 1", second + 1, third);
    }
}
