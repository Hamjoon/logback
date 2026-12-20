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
        Mockito.when(mockContext.getProperty("knownKey")).thenReturn("knownValue");
        // For any other key, the mock will return null by default

        // Also create a mock SaxEventInterpreter (required by the constructor)
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Act: create the interpretation context with the mocks and query properties
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        String known = ic.getProperty("knownKey");
        String unknown = ic.getProperty("unknownKey");

        // Assert: the known key should return the value supplied by the mock
        assertEquals("knownValue", known);
        // Unknown keys should propagate the null result from the Context
        assertNull(unknown);

        // Verify that the underlying Context was consulted with the exact keys
        Mockito.verify(mockContext).getProperty("knownKey");
        Mockito.verify(mockContext).getProperty("unknownKey");
    }
}
