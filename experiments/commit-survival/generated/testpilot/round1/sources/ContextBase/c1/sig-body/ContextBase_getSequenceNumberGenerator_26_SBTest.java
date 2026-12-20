package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_26_SBTest {

    @Test
    public void testGetSequenceNumberGenerator() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the SequenceNumberGenerator from the context
        SequenceNumberGenerator generator1 = context.getSequenceNumberGenerator();

        // Assert: the generator must not be null
        assertNotNull("The SequenceNumberGenerator should not be null", generator1);

        // Act again: request the generator a second time
        SequenceNumberGenerator generator2 = context.getSequenceNumberGenerator();

        // Assert: both calls must return the same instance (singleton per context)
        assertSame("Subsequent calls must return the same SequenceNumberGenerator instance",
                generator1, generator2);

        // Verify that the generator produces monotonically increasing numbers
        long first = generator1.getNextSequenceNumber();
        long second = generator1.getNextSequenceNumber();
        long third = generator1.getNextSequenceNumber();

        assertTrue("Sequence numbers should increase with each call", second > first);
        assertTrue("Sequence numbers should continue to increase", third > second);
    }
}
