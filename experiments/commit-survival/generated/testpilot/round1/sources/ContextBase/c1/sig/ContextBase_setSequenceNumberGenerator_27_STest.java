package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#setSequenceNumberGenerator(SequenceNumberGenerator)}.
 */
public class ContextBase_setSequenceNumberGenerator_27_STest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = Mockito.mock(SequenceNumberGenerator.class);
        Mockito.when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: set the mock generator on the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the generator stored inside the context is the same instance we supplied
        assertSame("The generator returned by getSequenceNumberGenerator() should be the one set",
                mockGenerator, context.getSequenceNumberGenerator());

        // Further assert that calls are delegated to the mock
        long seq = context.getSequenceNumberGenerator().getNextSequenceNumber();
        assertEquals("The sequence number should be the value supplied by the mock", 42L, seq);
        Mockito.verify(mockGenerator).getNextSequenceNumber();
    }
}
