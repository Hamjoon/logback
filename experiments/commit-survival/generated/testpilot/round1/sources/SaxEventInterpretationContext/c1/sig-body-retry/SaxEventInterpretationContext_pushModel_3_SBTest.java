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
        // Arrange – create a SaxEventInterpretationContext with mocked collaborators
        Context mockContext = Mockito.mock(Context.class);
        // The second argument of the constructor is a SaxEventInterpreter, not a PropertyContainer
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Use reflection to obtain the internal model stack (it is not part of the public API)
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ic);

        // Verify the stack starts empty
        assertTrue("Model stack should be empty before push", modelStack.isEmpty());

        // Act – push the first model
        Model firstModel = Mockito.mock(Model.class);
        ic.pushModel(firstModel);

        // Assert – the stack now contains exactly the first model on top
        assertEquals("Model stack size should be 1 after first push", 1, modelStack.size());
        assertSame("Top of the stack should be the first model", firstModel, modelStack.peek());

        // Act – push a second model
        Model secondModel = Mockito.mock(Model.class);
        ic.pushModel(secondModel);

        // Assert – the stack size increased and the second model is now on top
        assertEquals("Model stack size should be 2 after second push", 2, modelStack.size());
        assertSame("Top of the stack should be the second model", secondModel, modelStack.peek());
    }
}
