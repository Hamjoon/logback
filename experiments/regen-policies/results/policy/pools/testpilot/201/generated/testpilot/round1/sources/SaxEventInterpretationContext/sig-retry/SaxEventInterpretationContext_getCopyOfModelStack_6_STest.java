package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.util.Stack;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getCopyOfModelStack()}.
 */
public class SaxEventInterpretationContext_getCopyOfModelStack_6_STest {

    @Test
    public void testGetCopyOfModelStack() {
        // Arrange: create mocks for Context and SaxEventInterpreter, then the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create two mock Model instances and push them onto the internal stack
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);
        ic.pushModel(model1);
        ic.pushModel(model2);

        // Act: obtain a copy of the model stack
        Stack<Model> copyStack = ic.getCopyOfModelStack();

        // Assert: the copy reflects the current state of the internal stack
        assertNotNull("Copy of model stack should not be null", copyStack);
        assertEquals("Copy stack should contain two elements", 2, copyStack.size());
        // The order in a Stack is bottom‑to‑top, so the first element is model1, the top is model2
        assertThat(copyStack.get(0), sameInstance(model1));
        assertThat(copyStack.peek(), sameInstance(model2));

        // Assert: the returned stack is a different instance (i.e., a true copy)
        assertNotSame("Returned stack must be a different object from the internal stack",
                copyStack, ic.getCopyOfModelStack());

        // Mutate the copy and verify the internal stack is unchanged
        copyStack.pop(); // remove model2 from the copy
        assertEquals("Internal stack size must remain unchanged after mutating the copy",
                2, ic.getCopyOfModelStack().size());

        // Verify that the internal stack still contains both models in the correct order
        Stack<Model> freshCopy = ic.getCopyOfModelStack();
        assertThat(freshCopy.get(0), sameInstance(model1));
        assertThat(freshCopy.peek(), sameInstance(model2));
    }
}
