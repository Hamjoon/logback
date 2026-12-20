package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getSaxEventInterpretationContext()}.
 */
public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange: create a mock Context and a mock SaxEventInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext mockInterpretationContext =
                Mockito.mock(SaxEventInterpretationContext.class);

        // Create a concrete instance of the (normally abstract) SaxEventInterpreter
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockInterpretationContext) {
            @Override
            public void interpret(SaxEvent event) {
                // No‑op for this test
            }
        };

        // Act: retrieve the interpretation context via the method under test
        SaxEventInterpretationContext returned = interpreter.getSaxEventInterpretationContext();

        // Assert: the returned object is the same instance that was supplied at construction
        assertNotNull("The returned SaxEventInterpretationContext should not be null", returned);
        assertSame("The returned SaxEventInterpretationContext should be the same instance passed to the constructor",
                mockInterpretationContext, returned);
    }
}
