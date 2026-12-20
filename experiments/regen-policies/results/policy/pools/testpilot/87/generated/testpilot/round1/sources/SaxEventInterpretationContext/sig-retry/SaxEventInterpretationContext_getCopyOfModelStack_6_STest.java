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
        // Arrange: create a context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Create two distinct mock Model objects and push them onto the internal stack
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);
        ic.pushModel(model1);
        ic.pushModel(model2);

        // Act: obtain a copy of the model stack
        Stack<Model> copy = ic.getCopyOfModelStack();

        // Assert: the copy contains the same elements in the same order
        assertThat(copy, is(notNullValue()));
        assertThat(copy.size(), is(2));
        // Bottom of the stack (index 0) should be the first model pushed
        assertThat(copy.get(0), is(sameInstance(model1)));
        // Top of the stack should be the last model pushed
        assertThat(copy.peek(), is(sameInstance(model2)));

        // Modify the copy and ensure the original stack inside the context is unchanged
        Model popped = copy.pop();
        assertThat(popped, is(sameInstance(model2)));
        assertThat(copy.size(), is(1));

        // Getting a fresh copy from the context should still report two elements
        Stack<Model> freshCopy = ic.getCopyOfModelStack();
        assertThat(freshCopy.size(), is(2));
        assertThat(freshCopy.peek(), is(sameInstance(model2)));
    }
}
