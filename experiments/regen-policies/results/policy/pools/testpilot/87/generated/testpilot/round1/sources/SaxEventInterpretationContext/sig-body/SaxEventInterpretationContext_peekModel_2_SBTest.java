package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_peekModel_2_SBTest {

    @Test
    public void testPeekModel() throws Exception {
        // Arrange – create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockPropertyContainer);

        // Act & Assert – when the internal model stack is empty, peekModel() must return null
        assertNull("peekModel() should return null when the stack is empty", ic.peekModel());

        // Arrange – push a mock Model onto the internal stack via reflection
        Model mockModel = Mockito.mock(Model.class);
        java.lang.reflect.Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);
        assertNotNull("Internal modelStack should have been initialised", modelStack);
        modelStack.push(mockModel);

        // Act & Assert – now peekModel() must return the model that was just pushed
        assertSame("peekModel() should return the model on top of the stack", mockModel, ic.peekModel());
    }
}
