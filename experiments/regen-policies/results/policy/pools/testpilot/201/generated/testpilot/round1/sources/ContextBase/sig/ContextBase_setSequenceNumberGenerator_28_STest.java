package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#setSequenceNumberGenerator(SequenceNumberGenerator)}.
 */
public class ContextBase_setSequenceNumberGenerator_28_STest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase instance and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = Mockito.mock(SequenceNumberGenerator.class);
        // The mock will return a known value when its method is invoked
        Mockito.when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: set the mock generator on the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the getter should return the same instance that was set
        assertSame("The generator returned by getSequenceNumberGenerator should be the one that was set",
                mockGenerator, context.getSequenceNumberGenerator());

        // Assert: calling getNextSequenceNumber on the context should delegate to the mock
        long generated = context.getNextSequenceNumber();
        assertEquals("The sequence number should be the value supplied by the mock generator",
                42L, generated);

        // Verify that the mock's method was indeed invoked
        Mockito.verify(mockGenerator).getNextSequenceNumber();
    }
}
