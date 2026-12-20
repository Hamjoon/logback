package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_setSequenceNumberGenerator_28_SBTest {

    @Test
    public void testSetSequenceNumberGenerator() throws Exception {
        // Arrange: create a ContextBase and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        // Define the behavior of the mock: return a known value when asked
        when(mockGenerator.getNextSequenceNumber()).thenReturn(42L);

        // Act: inject the mock into the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Use reflection to obtain the (package‑private) field that stores the generator
        Field generatorField = ContextBase.class.getDeclaredField("sequenceNumberGenerator");
        generatorField.setAccessible(true);
        Object storedGenerator = generatorField.get(context);

        // Assert: the stored generator should be the mock we injected
        assertSame("ContextBase should store the injected SequenceNumberGenerator",
                mockGenerator, storedGenerator);

        // Additionally, verify that the mock works as expected when called directly
        long result = mockGenerator.getNextSequenceNumber();
        assertEquals("Mock should return the stubbed value", 42L, result);
        verify(mockGenerator, times(1)).getNextSequenceNumber();
    }
}
