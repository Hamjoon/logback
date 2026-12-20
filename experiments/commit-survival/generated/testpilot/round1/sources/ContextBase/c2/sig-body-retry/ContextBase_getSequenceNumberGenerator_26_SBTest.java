package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_26_SBTest {

    @Test
    public void testGetSequenceNumberGenerator() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the SequenceNumberGenerator twice
        SequenceNumberGenerator generator1 = context.getSequenceNumberGenerator();
        SequenceNumberGenerator generator2 = context.getSequenceNumberGenerator();

        // Assert: the generator is not null
        assertNotNull("The SequenceNumberGenerator should not be null", generator1);

        // Assert: both calls return the same instance (ContextBase caches it)
        assertSame(
                "Subsequent calls should return the same SequenceNumberGenerator instance",
                generator1, generator2);

        // Use reflection to invoke the (potentially non‑public) getNextSequenceNumber method
        Method nextSeqMethod = generator1.getClass()
                .getMethod("getNextSequenceNumber");

        // Assert: the generator produces monotonically increasing numbers
        long first = (Long) nextSeqMethod.invoke(generator1);
        long second = (Long) nextSeqMethod.invoke(generator1);
        assertEquals("Sequence numbers should increase by one", first + 1, second);
    }
}
