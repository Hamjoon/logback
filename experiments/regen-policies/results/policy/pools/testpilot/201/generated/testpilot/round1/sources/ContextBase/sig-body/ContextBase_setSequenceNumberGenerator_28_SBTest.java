package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_setSequenceNumberGenerator_28_SBTest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        // Define the behavior of the mock: return a known value
        when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: inject the mock into the context
        context.setSequenceNumberGenerator(mockGenerator);
        long result = context.getNextSequenceNumber();

        // Assert: the context should delegate to the mock and return the mock's value
        assertEquals("ContextBase should return the value supplied by the injected SequenceNumberGenerator",
                     42L, result);
        // Verify that the mock's method was indeed invoked
        verify(mockGenerator, times(1)).getNextSequenceNumber();
    }
}
