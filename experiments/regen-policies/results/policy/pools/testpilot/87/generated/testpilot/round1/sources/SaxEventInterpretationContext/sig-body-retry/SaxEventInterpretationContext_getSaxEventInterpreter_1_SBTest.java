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
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: retrieve the interpreter
        SaxEventInterpreter interpreterFirstCall = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is not null
        assertNotNull("The SaxEventInterpreter should not be null", interpreterFirstCall);

        // Act again: retrieve the interpreter a second time
        SaxEventInterpreter interpreterSecondCall = interpretationContext.getSaxEventInterpreter();

        // Assert: both calls return the same instance (no new objects are created)
        assertSame("Subsequent calls must return the same SaxEventInterpreter instance",
                interpreterFirstCall, interpreterSecondCall);
    }
}
