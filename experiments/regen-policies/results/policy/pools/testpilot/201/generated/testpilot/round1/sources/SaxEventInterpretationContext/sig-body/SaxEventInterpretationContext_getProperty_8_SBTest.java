package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 */
public class SaxEventInterpretationContext_getProperty_8_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a mock Context and define its behaviour
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("presentKey")).thenReturn("presentValue");
        Mockito.when(mockContext.getProperty("absentKey")).thenReturn(null);

        // SaxEventInterpretationContext delegates to the supplied Context
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(mockContext);

        // Act & Assert: existing key
        assertEquals("presentValue", interpretationContext.getProperty("presentKey"));
        // Act & Assert: missing key
        assertNull(interpretationContext.getProperty("absentKey"));

        // Verify that the underlying Context was queried with the exact keys
        Mockito.verify(mockContext).getProperty("presentKey");
        Mockito.verify(mockContext).getProperty("absentKey");
    }
}
