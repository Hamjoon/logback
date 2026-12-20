package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import java.util.Stack;
import org.junit.Test;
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
        // Arrange: create a context with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Action mockAction = Mockito.mock(Action.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockAction);

        // Push a few mock Model objects onto the internal stack
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);
        Model model3 = Mockito.mock(Model.class);
        ic.pushModel(model1);
        ic.pushModel(model2);
        ic.pushModel(model3);

        // Act: obtain a copy of the model stack
        Stack<Model> copyStack = ic.getCopyOfModelStack();

        // Assert: the copy contains the same elements in the same order
        assertThat(copyStack, is(not(sameInstance(ic.getCopyOfModelStack()))));
        assertEquals("Copy stack size should match original", 3, copyStack.size());

        // The stack is LIFO; the top element should be model3
        assertSame("Top element should be model3", model3, copyStack.peek());
        // Pop elements to verify order
        assertSame("First pop should return model3", model3, copyStack.pop());
        assertSame("Second pop should return model2", model2, copyStack.pop());
        assertSame("Third pop should return model1", model1, copyStack.pop());
        assertTrue("Copy stack should be empty after popping all elements", copyStack.isEmpty());

        // Ensure the original internal stack is untouched
        Stack<Model> originalAgain = ic.getCopyOfModelStack();
        assertEquals("Original stack size must remain unchanged", 3, originalAgain.size());
        assertSame("Original top element must still be model3", model3, originalAgain.peek());
    }
}
