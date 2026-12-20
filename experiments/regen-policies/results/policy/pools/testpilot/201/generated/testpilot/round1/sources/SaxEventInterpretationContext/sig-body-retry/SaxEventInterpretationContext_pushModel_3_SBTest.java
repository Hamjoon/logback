package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_pushModel_3_SBTest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        // The second argument of SaxEventInterpretationContext's constructor is a SaxEventInterpreter,
        // not a PropertyContainer. Use a mock of the correct type.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Model mockModel = Mockito.mock(Model.class);

        // SaxEventInterpretationContext has a constructor (Context, SaxEventInterpreter)
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: push the model onto the interpretation context
        ic.pushModel(mockModel);

        // Assert: the internal modelStack should contain the model as its top element
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        assertNotNull("modelStack should have been initialised", modelStack);
        assertEquals("modelStack should contain exactly one element after pushModel", 1, modelStack.size());
        assertSame("The model on top of the stack should be the one that was pushed", mockModel, modelStack.peek());
    }
}
