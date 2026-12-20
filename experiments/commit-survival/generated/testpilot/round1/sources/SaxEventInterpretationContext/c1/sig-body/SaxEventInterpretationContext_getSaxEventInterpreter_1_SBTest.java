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
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Act: instantiate the interpretation context with the mocked interpreter
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Assert: the getter must return the exact interpreter instance supplied at construction
        assertNotNull("The SaxEventInterpreter should not be null", interpretationContext.getSaxEventInterpreter());
        assertSame("The returned SaxEventInterpreter must be the one provided in the constructor",
                mockInterpreter, interpretationContext.getSaxEventInterpreter());
    }
}
