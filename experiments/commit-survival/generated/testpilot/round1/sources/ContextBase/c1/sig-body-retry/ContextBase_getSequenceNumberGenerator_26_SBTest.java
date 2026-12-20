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

        // Act: obtain the SequenceNumberGenerator from the context
        SequenceNumberGenerator generator1 = context.getSequenceNumberGenerator();

        // Assert: the generator must not be null
        assertNotNull("The SequenceNumberGenerator should not be null", generator1);

        // Act again: request the generator a second time
        SequenceNumberGenerator generator2 = context.getSequenceNumberGenerator();

        // Assert: both calls must return the same instance (singleton per context)
        assertSame(
                "Subsequent calls must return the same SequenceNumberGenerator instance",
                generator1, generator2);

        // -----------------------------------------------------------------
        // Verify that the generator produces monotonically increasing numbers.
        // The actual method name may vary across Logback versions, so we
        // obtain it reflectively. This avoids compile‑time coupling to a
        // specific signature while still exercising the expected behaviour.
        // -----------------------------------------------------------------
        Method nextSeqMethod = generator1.getClass()
                .getMethod("getNextSequenceNumber"); // throws NoSuchMethodException if absent

        long first = (Long) nextSeqMethod.invoke(generator1);
        long second = (Long) nextSeqMethod.invoke(generator1);
        long third = (Long) nextSeqMethod.invoke(generator1);

        assertTrue("Sequence numbers should increase with each call", second > first);
        assertTrue("Sequence numbers should continue to increase", third > second);
    }
}
