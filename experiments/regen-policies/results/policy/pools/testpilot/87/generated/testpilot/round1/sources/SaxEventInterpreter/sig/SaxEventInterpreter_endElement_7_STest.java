package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_endElement_7_STest {

    /**
     * Verifies that {@link SaxEventInterpreter#endElement(EndEvent)}:
     * <ul>
     *   <li>delegates the call to the current {@link Action#end(EndEvent)} implementation, and</li>
     *   <li>adds a {@link BodyEvent} attached to the {@link EndEvent} to the interpreter's internal event list.</li>
     * </ul>
     */
    @Test
    public void testEndElement() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the interpreter and inject a simple stack that we can
        //    control (the real ActionStack is package‑private).
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Simple stack that mimics the real ActionStack API (pushObject,
        // peekObject, popObject).  It stores objects in a Deque.
        class SimpleActionStack {
            private final java.util.Deque<Object> deque = new java.util.ArrayDeque<>();

            public void pushObject(Object o) { deque.push(o); }
            public Object peekObject() { return deque.peek(); }
            public Object popObject() { return deque.pop(); }
        }

        SimpleActionStack simpleStack = new SimpleActionStack();

        // Replace the private field "actionStack" with our simple implementation.
        Field actionStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actionStackField.setAccessible(true);
        actionStackField.set(interpreter, simpleStack);

        // -----------------------------------------------------------------
        // 2. Create a mock Action and push it onto the stack.
        // -----------------------------------------------------------------
        Action mockAction = Mockito.mock(Action.class);
        simpleStack.pushObject(mockAction);

        // -----------------------------------------------------------------
        // 3. Build an EndEvent that carries a BodyEvent.
        // -----------------------------------------------------------------
        // The element name is irrelevant for this test.
        EndEvent endEvent = new EndEvent("testElement");
        BodyEvent bodyEvent = new BodyEvent("some body text");
        // EndEvent has a package‑private field "bodyEvent".  Use reflection to set it.
        Field bodyField = EndEvent.class.getDeclaredField("bodyEvent");
        bodyField.setAccessible(true);
        bodyField.set(endEvent, bodyEvent);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        interpreter.endElement(endEvent);

        // -----------------------------------------------------------------
        // 5. Verify that the Action received the end() callback.
        // -----------------------------------------------------------------
        Mockito.verify(mockAction, Mockito.times(1)).end(endEvent);

        // -----------------------------------------------------------------
        // 6. Verify that the BodyEvent was added to the interpreter's event list.
        // -----------------------------------------------------------------
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(interpreter);

        assertNotNull("eventList should not be null", eventList);
        assertTrue("eventList should contain the BodyEvent", eventList.contains(bodyEvent));
    }
}
