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
        // Stub the mock to return a known value
        Mockito.when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: set the mock generator on the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the getter should return the same instance we set
        assertSame(
                "The generator returned by getSequenceNumberGenerator should be the one that was set",
                mockGenerator,
                context.getSequenceNumberGenerator()
        );

        // Assert: delegating through the stored generator yields the stubbed value
        long seq = context.getSequenceNumberGenerator().getNextSequenceNumber();
        assertEquals(
                "The sequence number should be the value supplied by the mock generator",
                42L,
                seq
        );

        // Verify that the mock's method was indeed invoked exactly once
        Mockito.verify(mockGenerator, Mockito.times(1)).getNextSequenceNumber();
    }
}
