package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_27_SBTest {

    @Test
    public void testGetSequenceNumberGenerator() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the SequenceNumberGenerator twice
        SequenceNumberGenerator generatorFirstCall = context.getSequenceNumberGenerator();
        SequenceNumberGenerator generatorSecondCall = context.getSequenceNumberGenerator();

        // Assert: the generator should never be null
        assertNotNull("SequenceNumberGenerator should not be null", generatorFirstCall);

        // Assert: both calls should return the same instance (singleton per ContextBase)
        assertSame(
                "Subsequent calls must return the same SequenceNumberGenerator instance",
                generatorFirstCall,
                generatorSecondCall
        );

        // The actual SequenceNumberGenerator interface in some Logback versions does not
        // expose a public getNextSequenceNumber() method. To keep the test robust across
        // versions we invoke the method reflectively.
        Method nextSeqMethod = generatorFirstCall.getClass()
                .getMethod("getNextSequenceNumber");

        // Assert: the generator should produce monotonically increasing numbers
        long firstNumber = (Long) nextSeqMethod.invoke(generatorFirstCall);
        long secondNumber = (Long) nextSeqMethod.invoke(generatorFirstCall);
        assertEquals(
                "Sequence numbers should increase by one",
                firstNumber + 1,
                secondNumber
        );
    }
}
