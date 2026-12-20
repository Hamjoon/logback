package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionMap;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.StartEvent;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() throws Exception {
        // -----------------------------------------------------------------
        // Prepare interpreter with a mock Action for element "known"
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // Mock collaborators required by the interpreter's constructor
        RuleStore ruleStore = mock(RuleStore.class);
        ElementPath elementPath = new ElementPath();
        ArrayList<SaxEvent> eventList = new ArrayList<>();

        // SaxEventInterpreter needs a Context, RuleStore, ElementPath and an event list
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // InterpretationContext (required by the interpreter)
        InterpretationContext ic = new InterpretationContext(context, null);
        interpreter.setInterpretationContext(ic);

        // ActionMap containing a mock Action for the element "known"
        ActionMap actionMap = new ActionMap();
        Action mockAction = mock(Action.class);
        // make begin() do nothing (default)
        actionMap.put("known", mockAction);
        interpreter.setActionMap(actionMap);

        // -----------------------------------------------------------------
        // 1) Element that has a registered Action ("known")
        // -----------------------------------------------------------------
        StartEvent knownEvent = new StartEvent(
                elementPath,          // elementPath
                "",                   // namespaceURI
                "known",              // localName
                "known",              // qName
                new AttributesImpl(),// attributes
                null                  // locator
        );
        interpreter.startElement(knownEvent);

        // Verify that the mock Action received the correct begin() call
        verify(mockAction, times(1)).setContext(context);
        verify(mockAction, times(1)).setInterpretationContext(ic);
        verify(mockAction, times(1)).begin(eq(ic), eq("known"), any(AttributesImpl.class));

        // Inspect the private actionStack to ensure the mock Action is on top
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> stack = (Stack<Action>) stackField.get(interpreter);
        assertEquals("Stack should contain exactly one element after first startElement", 1, stack.size());
        assertSame("Top of the stack must be the mock Action", mockAction, stack.peek());

        // -----------------------------------------------------------------
        // 2) Element that has no registered Action ("unknown")
        // -----------------------------------------------------------------
        StartEvent unknownEvent = new StartEvent(
                elementPath,
                "",
                "unknown",
                "unknown",
                new AttributesImpl(),
                null
        );
        interpreter.startElement(unknownEvent);

        // After processing an unknown element, a NOPAction must be pushed
        assertEquals("Stack should contain two elements after second startElement", 2, stack.size());
        Action topAction = stack.peek();
        assertTrue("Top of the stack must be a NOPAction for unknown elements", topAction instanceof NOPAction);

        // The NOPAction should have received the proper context and interpretation context
        NOPAction nop = (NOPAction) topAction;
        assertEquals("NOPAction must have the same context as the interpreter", context, nop.getContext());
        // No exception should have been thrown, and begin() on NOPAction is a no‑op
    }
}
