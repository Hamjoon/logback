package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_27_STest {

    @Test
    public void testGetSequenceNumberGenerator() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the SequenceNumberGenerator
        SequenceNumberGenerator generator1 = context.getSequenceNumberGenerator();

        // Assert: the generator must not be null
        assertNotNull("SequenceNumberGenerator should not be null", generator1);

        // Act: request two consecutive sequence numbers
        long first = generator1.getNextSequenceNumber();
        long second = generator1.getNextSequenceNumber();

        // Assert: the second number must be greater than the first
        assertTrue("Second sequence number should be greater than the first", second > first);

        // Act: obtain the generator a second time
        SequenceNumberGenerator generator2 = context.getSequenceNumberGenerator();

        // Assert: both calls should return the same instance (singleton per context)
        assertSame("Subsequent calls should return the same SequenceNumberGenerator instance",
                generator1, generator2);
    }
}
