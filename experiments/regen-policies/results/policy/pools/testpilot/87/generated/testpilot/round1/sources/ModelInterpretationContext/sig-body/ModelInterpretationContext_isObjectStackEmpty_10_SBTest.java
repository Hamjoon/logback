package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isObjectStackEmpty()}.
 */
public class ModelInterpretationContext_isObjectStackEmpty_10_SBTest {

    @Test
    public void testIsObjectStackEmpty() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially the object stack must be empty
        assertThat("Stack should be empty right after construction", mic.isObjectStackEmpty(), is(true));

        // Act: push an object onto the stack
        mic.pushObject("first-element");

        // Assert: the stack is no longer empty
        assertThat("Stack should not be empty after a push", mic.isObjectStackEmpty(), is(false));

        // Act: pop the object we just pushed
        Object popped = mic.popObject();

        // Verify that the popped object is the one we pushed
        assertEquals("Popped element must be the one that was pushed", "first-element", popped);

        // Finally, the stack must be empty again
        assertThat("Stack should be empty after popping the only element", mic.isObjectStackEmpty(), is(true));
    }
}
