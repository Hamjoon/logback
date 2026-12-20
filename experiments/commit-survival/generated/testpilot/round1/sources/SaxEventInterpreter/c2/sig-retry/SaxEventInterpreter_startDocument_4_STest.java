package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_STest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create the required collaborators
        Context context = new ContextBase();                         // a real Context implementation
        RuleStore ruleStore = Mockito.mock(RuleStore.class);        // mock RuleStore
        ElementPath elementPath = new ElementPath();                // a fresh ElementPath
        List<SaxEvent> initialEventList = new ArrayList<>();        // empty event list

        // Create the interpreter with the proper constructor
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                elementPath,
                initialEventList
        );

        // Act: invoke the method under test
        interpreter.startDocument();

        // Assert: the internal event list must be non‑null and empty
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(interpreter);
        assertNotNull("eventList should be initialised", eventList);
        assertTrue("eventList should be empty after startDocument()", eventList.isEmpty());

        // Assert: the action stack must contain exactly one element – a NOPAction
        Field actionStackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        actionStackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) actionStackField.get(interpreter);
        assertNotNull("actionStack should be initialised", actionStack);
        assertEquals("actionStack should contain a single NOPAction", 1, actionStack.size());
        assertTrue("Top of actionStack should be a NOPAction", actionStack.peek() instanceof NOPAction);
    }
}
