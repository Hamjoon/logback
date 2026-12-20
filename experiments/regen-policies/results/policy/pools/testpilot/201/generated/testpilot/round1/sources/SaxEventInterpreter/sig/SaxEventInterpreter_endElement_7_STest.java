package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SaxEventInterpreter#endElement(EndEvent)}.
 */
public class SaxEventInterpreter_endElement_7_STest {

    @Test
    public void testEndElement() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create the interpreter instance
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Mock the Context (not used directly in this test but required for a
        // fully‑initialised interpreter)
        Context mockContext = Mockito.mock(Context.class);
        // Use reflection to inject the mock context into the interpreter
        java.lang.reflect.Field ctxField = SaxEventInterpreter.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(interpreter, mockContext);

        // Prepare the object stack – the interpreter expects an object to be
        // present when endElement is called.
        Stack<Object> objectStack = new Stack<>();
        objectStack.push(new Object()); // dummy object
        java.lang.reflect.Field objStackField = SaxEventInterpreter.class.getDeclaredField("objectStack");
        objStackField.setAccessible(true);
        objStackField.set(interpreter, objectStack);

        // Prepare the action stack with a mock Action
        Stack<Action> actionStack = new Stack<>();
        Action mockAction = Mockito.mock(Action.class);
        actionStack.push(mockAction);
        java.lang.reflect.Field actStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actStackField.setAccessible(true);
        actStackField.set(interpreter, actionStack);

        // Mock EndEvent that will be passed to endElement
        EndEvent endEvent = Mockito.mock(EndEvent.class);

        // ----- Act -----------------------------------------------------------
        interpreter.endElement(endEvent);

        // ----- Assert --------------------------------------------------------
        // Verify that the Action's end method was invoked with the same EndEvent
        Mockito.verify(mockAction).end(endEvent);

        // Both stacks should be empty after processing the end element
        assertTrue("objectStack should be empty after endElement", objectStack.isEmpty());
        assertTrue("actionStack should be empty after endElement", actionStack.isEmpty());
    }
}
