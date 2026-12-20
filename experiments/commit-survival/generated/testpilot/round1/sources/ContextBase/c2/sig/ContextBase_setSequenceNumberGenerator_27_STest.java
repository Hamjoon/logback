package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_setSequenceNumberGenerator_27_STest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase instance and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: set the mock generator on the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the generator retrieved from the context is the same mock instance
        SequenceNumberGenerator retrieved = context.getSequenceNumberGenerator();
        assertSame("The retrieved generator should be the same instance that was set", mockGenerator, retrieved);

        // Verify that the mock's behavior is used when generating a sequence number
        long seq = retrieved.getNextSequenceNumber();
        assertEquals("The sequence number should be the value stubbed in the mock", 42L, seq);
        // Also verify that the mock method was indeed called
        verify(mockGenerator, times(1)).getNextSequenceNumber();
    }
}
