package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_endElement_7_STest {

    @Test
    public void testEndElement() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a mock Action and a simple Context
        Action mockAction = Mockito.mock(Action.class);
        Context context = new ContextBase();

        // Instantiate the interpreter
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // Use reflection to obtain the private stacks used by SaxEventInterpreter
        Field objectStackField = SaxEventInterpreter.class.getDeclaredField("objectStack");
        objectStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> objectStack = (Stack<Object>) objectStackField.get(interpreter);

        Field actionStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actionStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) actionStackField.get(interpreter);

        // Push the mock action onto both stacks to simulate a started element
        objectStack.push(mockAction);
        actionStack.push(mockAction);

        // Create an EndEvent that will be passed to endElement
        EndEvent endEvent = new EndEvent("test-element");

        // Act ----------------------------------------------------------------
        interpreter.endElement(endEvent);

        // Assert -------------------------------------------------------------
        // Verify that the mock action's end method was invoked exactly once with the same EndEvent
        verify(mockAction, times(1)).end(endEvent);

        // After processing, both stacks should be empty
        assertTrue("objectStack should be empty after endElement", objectStack.isEmpty());
        assertTrue("actionStack should be empty after endElement", actionStack.isEmpty());
    }
}
