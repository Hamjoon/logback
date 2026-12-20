package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getSaxEventInterpreter_1_SBTest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create the collaborators required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Act: instantiate the interpretation context with the mocked interpreter
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Stub the interpreter so that it returns the newly created interpretation context
        Mockito.when(mockInterpreter.getInterpretationContext()).thenReturn(interpretationContext);

        // Retrieve the interpreter from the context
        SaxEventInterpreter interpreter = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is not null and is correctly linked back to the context
        assertNotNull("SaxEventInterpreter should not be null", interpreter);
        assertSame("Interpreter should reference the original SaxEventInterpretationContext",
                interpretationContext, interpreter.getInterpretationContext());
    }
}
