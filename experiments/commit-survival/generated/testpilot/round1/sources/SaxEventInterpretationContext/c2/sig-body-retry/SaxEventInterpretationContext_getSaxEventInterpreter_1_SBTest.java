package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getSaxEventInterpreter()}.
 */
public class SaxEventInterpretationContext_getSaxEventInterpreter_1_SBTest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create a mock Context and a mock SaxEventInterpreter,
        // then instantiate the interpretation context with both.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: retrieve the SaxEventInterpreter from the context.
        Object interpreter = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is non‑null and implements the expected interface.
        assertNotNull("SaxEventInterpreter should not be null", interpreter);
        assertTrue("Returned object should be an instance of SaxEventInterpreter",
                interpreter instanceof SaxEventInterpreter);
    }
}
