package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_setSequenceNumberGenerator_27_SBTest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase instance and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        // Stub the generator to return a known value
        when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: inject the mock generator into the context
        context.setSequenceNumberGenerator(mockGenerator);
        long result = context.getNextSequenceNumber();

        // Assert: the result should be the stubbed value and the mock should have been invoked
        assertEquals("ContextBase should delegate to the injected SequenceNumberGenerator",
                     42L, result);
        verify(mockGenerator, times(1)).getNextSequenceNumber();
    }
}
