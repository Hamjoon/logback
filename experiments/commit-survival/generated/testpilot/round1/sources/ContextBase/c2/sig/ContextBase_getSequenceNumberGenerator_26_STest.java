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

        // The same generator instance should be returned on subsequent calls
        SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
        assertSame("Subsequent calls should return the same generator instance", generator, secondCall);

        // The generator should produce monotonically increasing numbers
        long first = generator.getNextSequenceNumber();
        long second = generator.getNextSequenceNumber();
        long third = generator.getNextSequenceNumber();

        assertTrue("Second sequence number should be greater than the first", second > first);
        assertTrue("Third sequence number should be greater than the second", third > second);
        // Typically the generator increments by 1; verify this expectation
        assertEquals("Sequence numbers should increment by 1", first + 1, second);
        assertEquals("Sequence numbers should increment by 1", second + 1, third);
    }
}
