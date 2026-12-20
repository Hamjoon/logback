package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Stack;

/**
 * Test for {@link ModelInterpretationContext#getObjectStack()}.
 */
public class ModelInterpretationContext_getObjectStack_9_STest {

    @Test
    public void testGetObjectStack() {
        // Arrange: create the minimal collaborators required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: instantiate the class under test.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Assert: the stack is non‑null and initially empty.
        Stack<Object> stack = mic.getObjectStack();
        assertNotNull("Object stack should not be null", stack);
        assertTrue("Object stack should be empty initially", stack.isEmpty());

        // Exercise the stack: push an element, verify state, then pop it.
        String testElement = "testElement";
        stack.push(testElement);
        assertFalse("Object stack should contain an element after push", stack.isEmpty());
        assertEquals("Top of the stack should be the pushed element", testElement, stack.peek());

        Object popped = stack.pop();
        assertEquals("Popped element should be the one that was pushed", testElement, popped);
        assertTrue("Object stack should be empty after pop", stack.isEmpty());
    }
}
