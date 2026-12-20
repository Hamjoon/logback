package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() throws Exception {
        // Arrange: create a mock Context and the interpreter under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // Create a simple StartEvent (no attributes, line number 0)
        StartEvent startEvent = new StartEvent("testElement", null, 0);

        // Act: invoke the method under test
        interpreter.startElement(startEvent);

        // Assert 1: the internal event stack must contain exactly the StartEvent we passed
        Field stackField = SaxEventInterpreter.class.getDeclaredField("eventStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> eventStack = (Stack<Object>) stackField.get(interpreter);
        assertEquals("Event stack should contain one element after startElement", 1, eventStack.size());
        assertSame("The element on the stack must be the same StartEvent instance",
                startEvent, eventStack.peek());

        // Assert 2: the current action should be a NOPAction (default when no mapping exists)
        Field actionField = SaxEventInterpreter.class.getDeclaredField("action");
        actionField.setAccessible(true);
        Action currentAction = (Action) actionField.get(interpreter);
        assertTrue("Current action should be an instance of NOPAction", currentAction instanceof NOPAction);
    }
}
