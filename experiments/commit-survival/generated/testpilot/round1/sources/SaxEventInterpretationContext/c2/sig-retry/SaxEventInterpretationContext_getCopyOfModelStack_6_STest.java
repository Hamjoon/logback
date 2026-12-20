package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfModelStack_6_STest {

    @Test
    public void testGetCopyOfModelStack() throws Exception {
        // Arrange: create mocks for Context and SaxEventInterpreter and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create two mock Model instances and push them onto the internal stack
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);
        ic.pushModel(model1);
        ic.pushModel(model2);

        // Use reflection to obtain the original internal stack for later verification
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> originalStack = (Stack<Model>) stackField.get(ic);
        assertEquals("pre‑condition: original stack should contain two elements", 2, originalStack.size());

        // Act: obtain a copy of the model stack
        Stack<Model> copyStack = ic.getCopyOfModelStack();

        // Assert: the copy is a different object
        assertNotSame("copyStack should be a different instance from the internal stack", originalStack, copyStack);

        // Assert: the copy contains the same elements in the same order
        assertEquals("copyStack should have the same size as the original", originalStack.size(), copyStack.size());
        // Stack iteration order: bottom (index 0) to top (last index)
        assertEquals("first element (bottom) should be model1", model1, copyStack.get(0));
        assertEquals("second element (top) should be model2", model2, copyStack.get(1));

        // Modify the copy and verify the original is unaffected
        copyStack.pop(); // removes model2 from the copy
        assertEquals("original stack size must remain unchanged after mutating the copy", 2, originalStack.size());
        assertEquals("original top element must still be model2", model2, originalStack.peek());
    }
}
