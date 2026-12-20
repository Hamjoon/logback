package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getSaxEventInterpreter_1_SBTest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create the collaborators required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        Action mockAction = Mockito.mock(Action.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);

        // Act: instantiate the interpretation context and retrieve the interpreter
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockModel, mockAction, mockPropertyContainer);
        SaxEventInterpreter interpreter = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is not null and is correctly linked back to the context
        assertNotNull("SaxEventInterpreter should not be null", interpreter);
        // The interpreter should hold a reference to the same interpretation context
        assertSame("Interpreter should reference the original SaxEventInterpretationContext",
                interpretationContext, interpreter.getInterpretationContext());
    }
}
