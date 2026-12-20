package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_pushModel_3_STest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context and a mock SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // SaxEventInterpretationContext requires both a Context and a SaxEventInterpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Arrange: create a mock Model
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the model onto the interpretation context
        ic.pushModel(mockModel);

        // Assert: the internal model stack should contain the model as its top element
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        assertNotNull("modelStack should not be null", modelStack);
        assertEquals("modelStack should contain exactly one element", 1, modelStack.size());
        assertSame("The model on top of the stack should be the one we pushed", mockModel, modelStack.peek());
    }
}
