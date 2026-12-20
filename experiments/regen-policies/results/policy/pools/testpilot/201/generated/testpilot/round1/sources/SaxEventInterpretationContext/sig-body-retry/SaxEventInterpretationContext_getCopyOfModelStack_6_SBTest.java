package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfModelStack_6_SBTest {

    @Test
    public void testGetCopyOfModelStack() throws Exception {
        // Arrange – create a SaxEventInterpretationContext with mocked collaborators
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Obtain the internal modelStack via reflection (it is protected in the superclass)
        Field modelStackField = SaxEventInterpretationContext.class.getSuperclass()
                .getDeclaredField("modelStack");
        modelStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> internalStack = (Stack<Model>) modelStackField.get(ic);

        // Populate the internal stack with two distinct mock Model instances
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);
        internalStack.push(modelA);
        internalStack.push(modelB);

        // Act – retrieve a copy of the model stack
        Stack<Model> copyStack = ic.getCopyOfModelStack();

        // Assert – the copy is a different object
        assertNotSame("The returned stack should be a new instance", internalStack, copyStack);

        // Assert – the copy contains the same elements in the same order
        assertEquals("Copy should have the same size as the original", internalStack.size(), copyStack.size());
        assertArrayEquals("Elements of the copy should match the original",
                internalStack.toArray(), copyStack.toArray());

        // Mutate the copy and verify the original is unaffected
        copyStack.pop(); // remove the top element (modelB)
        assertEquals("Original stack size must remain unchanged after mutating the copy",
                2, internalStack.size());
        assertEquals("Top element of the original stack must still be modelB",
                modelB, internalStack.peek());
    }
}
