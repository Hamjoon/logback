package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionList;   // corrected import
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
public class SaxEventInterpretationContext_getCopyOfModelStack_6_SBTest {

    @Test
    public void testGetCopyOfModelStack() {
        // Arrange: create a context with a mocked Context and an empty ActionList
        Context mockContext = Mockito.mock(Context.class);
        ActionList actionList = new ActionList();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, actionList);

        // Push two mock Model objects onto the internal stack
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);
        ic.pushModel(modelA);
        ic.pushModel(modelB);

        // Act: obtain a copy of the model stack
        Stack<Model> copyStack = ic.getCopyOfModelStack();

        // Assert: the copy is a different instance
        assertNotSame("The returned stack should be a new instance", copyStack, ic.getCopyOfModelStack());

        // Assert: the copy contains the same elements in the same order
        assertThat(copyStack.size(), is(2));
        // The top of the stack should be modelB (last pushed)
        assertThat(copyStack.peek(), sameInstance(modelB));
        // The element below should be modelA
        copyStack.pop(); // remove modelB
        assertThat(copyStack.peek(), sameInstance(modelA));

        // Modify the copy and ensure the original internal stack is unaffected
        copyStack.pop(); // now copyStack is empty
        assertThat("Modifying the copy must not affect the original stack size",
                ic.getCopyOfModelStack().size(), is(2));

        // Verify that a fresh copy reflects the original state again
        Stack<Model> freshCopy = ic.getCopyOfModelStack();
        assertThat(freshCopy.size(), is(2));
        assertThat(freshCopy.peek(), sameInstance(modelB));
    }
}
