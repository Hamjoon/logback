package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getSaxEventInterpretationContext()}.
 */
public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange: create a mock Context and a real InterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext ic = new InterpretationContext(mockContext, "test");

        // Create a concrete instance of the (normally abstract) SaxEventInterpreter
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, ic) {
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
                ic, returned);
    }
}
