package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpretationContext_getProperty_7_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a mock Context and define its behaviour
        Context mockContext = mock(Context.class);
        String key = "sampleKey";
        String expectedValue = "sampleValue";
        when(mockContext.getProperty(key)).thenReturn(expectedValue);

        // Act: create the interpretation context with the mock and retrieve the property
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);
        String actualValue = ic.getProperty(key);

        // Assert: the value returned matches the stubbed value and the context was queried
        assertEquals("The property value should be delegated to the underlying Context",
                     expectedValue, actualValue);
        verify(mockContext, times(1)).getProperty(key);
    }
}
