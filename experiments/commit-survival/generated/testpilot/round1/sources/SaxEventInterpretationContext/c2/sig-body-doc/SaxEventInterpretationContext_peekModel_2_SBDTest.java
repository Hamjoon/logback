package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_peekModel_2_SBDTest {

    @Test
    public void testPeekModel() throws Exception {
        // Arrange: create a context and the interpretation context under test
        Context context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        // Use reflection to obtain the private modelStack field
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        // Ensure the stack is empty at start
        assertTrue("modelStack should be empty initially", modelStack.isEmpty());

        // Act & Assert: peekModel should return null when the stack is empty
        assertNull("peekModel() must return null when the stack is empty", ic.peekModel());

        // Arrange: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        modelStack.push(mockModel);
        assertEquals("modelStack should contain exactly one element", 1, modelStack.size());

        // Act: call peekModel again
        Model result = ic.peekModel();

        // Assert: the returned model is the one we pushed
        assertSame("peekModel() must return the model at the top of the stack", mockModel, result);
    }
}
