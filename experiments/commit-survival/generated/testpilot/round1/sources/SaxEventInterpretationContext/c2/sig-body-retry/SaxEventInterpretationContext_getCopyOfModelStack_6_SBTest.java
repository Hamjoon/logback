package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.Stack;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getCopyOfModelStack()}.
 */
public class SaxEventInterpretationContext_getCopyOfModelStack_6_SBTest {

    @Test
    public void testGetCopyOfModelStack() {
        // Arrange: create a context with a couple of models on its stack
        Context mockContext = Mockito.mock(Context.class);
        // The constructor of SaxEventInterpretationContext expects a SaxEventInterpreter,
        // not a PropertyContainer. Use a mock of the correct type.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);
        ic.pushModel(modelA);
        ic.pushModel(modelB);

        // Act: obtain a copy of the internal model stack
        Stack<Model> copy = ic.getCopyOfModelStack();

        // Assert: the copy reflects the current stack content and order
        assertEquals("Copy should contain the two pushed models", 2, copy.size());
        assertSame("Top of the copy should be the last pushed model", modelB, copy.peek());

        // Modify the copy and verify that the original stack is unaffected
        copy.pop(); // remove the top element from the copy only
        assertEquals("Original stack size must remain unchanged after mutating the copy",
                     2, ic.getCopyOfModelStack().size());

        // Ensure that each call returns a new Stack instance (i.e., not the same reference)
        Stack<Model> secondCopy = ic.getCopyOfModelStack();
        assertNotSame("Each call should return a fresh copy, not the same instance", copy, secondCopy);
    }
}
