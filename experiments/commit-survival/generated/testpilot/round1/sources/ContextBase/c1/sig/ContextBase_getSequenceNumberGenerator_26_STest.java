package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_26_STest {

    @Test
    public void testGetSequenceNumberGenerator() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the SequenceNumberGenerator
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();

        // Assert: the generator must not be null
        assertNotNull("SequenceNumberGenerator should not be null", generator);

        // Assert: subsequent calls should return the same instance (singleton per context)
        SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
        assertSame("Subsequent calls must return the same generator instance", generator, secondCall);

        // Act & Assert: verify that the generator produces a monotonically increasing sequence
        long first = generator.getNextSequenceNumber();
        long second = generator.getNextSequenceNumber();
        assertEquals("Second sequence number should be first + 1", first + 1, second);

        // Additional check: ensure that the sequence continues correctly after a few more calls
        long third = generator.getNextSequenceNumber();
        assertEquals("Third sequence number should be second + 1", second + 1, third);
    }
}
