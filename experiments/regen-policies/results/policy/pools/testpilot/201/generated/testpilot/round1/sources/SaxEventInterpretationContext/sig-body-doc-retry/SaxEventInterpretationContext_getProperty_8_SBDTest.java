package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpretationContext_getProperty_8_SBDTest {

    @Test
    public void testGetProperty() {
        // Arrange: mock a Context and stub its getProperty for a key that is NOT in the local map
        Context mockContext = mock(Context.class);
        when(mockContext.getProperty("missingKey")).thenReturn("defaultFromContext");

        // Mock the required SaxEventInterpreter (its behavior is not needed for this test)
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);

        // Create the SaxEventInterpretationContext with the mocked Context and Interpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Add a property directly to the interpretation context's internal map
        ic.addSubstitutionProperty("presentKey", "valueFromMap");

        // Act & Assert: key present in the local map should be returned directly
        assertEquals("valueFromMap", ic.getProperty("presentKey"));
        // Verify that the Context was NOT consulted for the present key
        verify(mockContext, never()).getProperty("presentKey");

        // Act & Assert: key absent from the local map should be delegated to the Context
        assertEquals("defaultFromContext", ic.getProperty("missingKey"));
        // Verify that the Context was consulted exactly once for the missing key
        verify(mockContext, times(1)).getProperty("missingKey");
    }
}
