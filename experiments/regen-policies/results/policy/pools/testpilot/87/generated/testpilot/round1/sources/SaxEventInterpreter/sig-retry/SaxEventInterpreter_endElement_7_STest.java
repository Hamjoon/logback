package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_endElement_7_STest {

    /**
     * Verifies that {@link SaxEventInterpreter#endElement(EndEvent)}:
     * <ul>
     *   <li>delegates the call to the current {@link Action#end(SaxEventInterpretationContext, String)} implementation, and</li>
     *   <li>adds a {@link BodyEvent} attached to the {@link EndEvent} to the interpreter's internal event list.</li>
     * </ul>
     */
    @Test
    public void testEndElement() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the interpreter and inject a simple stack that we can
        //    control (the real ActionStack is package‑private).
        // -----------------------------------------------------------------
        // Mock the collaborators required by the SaxEventInterpreter constructor.
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        // Create the interpreter with the mocked collaborators.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                eventList
        );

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
        // Mock a Locator – its actual behaviour is irrelevant for this test.
        Locator mockLocator = Mockito.mock(Locator.class);

        // EndEvent constructor: (String elementName, String namespaceURI,
        // String qName, Locator locator)
        EndEvent endEvent = new EndEvent("testElement", null, null, mockLocator);

        // BodyEvent constructor: (String body, Locator locator)
        BodyEvent bodyEvent = new BodyEvent("some body text", mockLocator);

        // EndEvent has a package‑private field "bodyEvent".  Use reflection to set it.
        Field bodyField = EndEvent.class.getDeclaredField("bodyEvent");
        bodyField.setAccessible(true);
        bodyField.set(endEvent, bodyEvent);

        // -----------------------------------------------------------------
        // 4. Provide a mock interpretation context that the interpreter will
        //    pass to the Action.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext mockInterpretationContext =
                Mockito.mock(SaxEventInterpretationContext.class);
        Field icField = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        icField.set(interpreter, mockInterpretationContext);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        interpreter.endElement(endEvent);

        // -----------------------------------------------------------------
        // 6. Verify that the Action received the end() callback with the
        //    correct arguments.
        // -----------------------------------------------------------------
        Mockito.verify(mockAction, Mockito.times(1))
                .end(mockInterpretationContext, "testElement");

        // -----------------------------------------------------------------
        // 7. Verify that the BodyEvent was added to the interpreter's event list.
        // -----------------------------------------------------------------
        // The event list is the same instance we passed to the constructor,
        // but we read it via reflection to stay consistent with the original
        // test style.
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> internalEventList = (List<SaxEvent>) eventListField.get(interpreter);

        assertNotNull("eventList should not be null", internalEventList);
        assertTrue("eventList should contain the BodyEvent", internalEventList.contains(bodyEvent));
    }
}
