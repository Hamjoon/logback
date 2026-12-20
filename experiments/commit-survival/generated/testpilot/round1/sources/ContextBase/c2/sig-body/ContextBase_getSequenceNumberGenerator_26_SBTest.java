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

        // Act: obtain the SequenceNumberGenerator twice
        SequenceNumberGenerator generator1 = context.getSequenceNumberGenerator();
        SequenceNumberGenerator generator2 = context.getSequenceNumberGenerator();

        // Assert: the generator is not null
        assertNotNull("The SequenceNumberGenerator should not be null", generator1);

        // Assert: both calls return the same instance (ContextBase caches it)
        assertSame("Subsequent calls should return the same SequenceNumberGenerator instance",
                generator1, generator2);

        // Assert: the generator produces monotonically increasing numbers
        long first = generator1.getNextSequenceNumber();
        long second = generator1.getNextSequenceNumber();
        assertEquals("Sequence numbers should increase by one", first + 1, second);
    }
}
