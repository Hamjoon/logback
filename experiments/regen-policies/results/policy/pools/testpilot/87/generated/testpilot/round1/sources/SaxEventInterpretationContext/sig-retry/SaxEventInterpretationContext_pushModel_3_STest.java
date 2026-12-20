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
        // Arrange – create a context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create a mock Model that will be pushed onto the stack
        Model mockModel = Mockito.mock(Model.class);

        // Act – push the model
        ic.pushModel(mockModel);

        // -----------------------------------------------------------------
        // Verify internal state via reflection (the stack is private)
        // -----------------------------------------------------------------
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        // The stack must contain exactly one element and it must be the model we pushed
        assertEquals("Model stack should contain one element after pushModel", 1, modelStack.size());
        assertSame("The element on the stack must be the model that was pushed", mockModel, modelStack.peek());

        // -----------------------------------------------------------------
        // Verify behavioural contract – popModel should return the same model
        // -----------------------------------------------------------------
        Model popped = ic.popModel();
        assertSame("popModel must return the same instance that was pushed", mockModel, popped);

        // After popping, the stack must be empty again
        assertTrue("Model stack should be empty after popModel", modelStack.isEmpty());
    }
}
