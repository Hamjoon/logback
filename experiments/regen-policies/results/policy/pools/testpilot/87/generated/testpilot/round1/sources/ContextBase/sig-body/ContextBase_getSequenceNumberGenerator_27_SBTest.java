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

        // Act: retrieve the SequenceNumberGenerator twice
        SequenceNumberGenerator generatorFirstCall = context.getSequenceNumberGenerator();
        SequenceNumberGenerator generatorSecondCall = context.getSequenceNumberGenerator();

        // Assert: the generator should never be null
        assertNotNull("SequenceNumberGenerator should not be null", generatorFirstCall);

        // Assert: both calls should return the same instance (singleton per ContextBase)
        assertSame("Subsequent calls must return the same SequenceNumberGenerator instance",
                generatorFirstCall, generatorSecondCall);

        // Assert: the generator should produce monotonically increasing numbers
        long firstNumber = generatorFirstCall.getNextSequenceNumber();
        long secondNumber = generatorFirstCall.getNextSequenceNumber();
        assertEquals("Sequence numbers should increase by one", firstNumber + 1, secondNumber);
    }
}
