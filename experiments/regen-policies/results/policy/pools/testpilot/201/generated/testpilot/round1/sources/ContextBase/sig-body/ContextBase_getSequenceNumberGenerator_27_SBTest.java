package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_27_SBTest {

    @Test
    public void testGetSequenceNumberGenerator() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the SequenceNumberGenerator
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();

        // Assert: the generator should not be null
        assertNotNull("SequenceNumberGenerator should not be null", generator);

        // Assert: subsequent calls should return the same instance (singleton per context)
        SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
        assertSame("Subsequent calls must return the same instance", generator, secondCall);

        // Assert: the generator should produce monotonically increasing numbers
        long first = generator.getNextSequenceNumber();
        long second = generator.getNextSequenceNumber();
        assertTrue("Second sequence number should be greater than the first", second > first);
    }
}
