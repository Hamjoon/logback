package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfModelStack_6_SBTest {

    @Test
    public void testGetCopyOfModelStack() {
        // Arrange: create mocks for Context and SaxEventInterpreter, then the interpretation context
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create two distinct mock Model objects and push them onto the internal stack
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);
        ic.pushModel(modelA);
        ic.pushModel(modelB); // modelB is now on top of the stack

        // Act: obtain a copy of the model stack
        Stack<Model> copyStack = ic.getCopyOfModelStack();

        // Assert: the copy is a different instance
        assertNotSame("The returned stack should be a new instance", ic.getCopyOfModelStack(), copyStack);

        // Assert: the copy contains the same elements in the same order
        assertEquals("Copy stack size should match original", 2, copyStack.size());
        // The top of the original stack is modelB, then modelA
        assertEquals("Top element should be modelB", modelB, copyStack.peek());

        // Pop to check the second element
        Model popped = copyStack.pop();
        assertEquals("Popped element should be modelB", modelB, popped);
        assertEquals("Next element should be modelA", modelA, copyStack.peek());

        // Ensure that mutating the copy does not affect the original internal stack
        copyStack.pop(); // now copyStack is empty
        assertEquals("Original internal stack should remain unchanged (size 2)", 2, ic.getCopyOfModelStack().size());

        // Verify that the original internal stack still has modelB on top
        Stack<Model> originalCopy = ic.getCopyOfModelStack();
        assertEquals("Original top element should still be modelB", modelB, originalCopy.peek());
    }
}
