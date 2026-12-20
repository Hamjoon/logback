package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() throws Exception {
        // Arrange: create the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // Create the interpreter with the full constructor signature
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Mock the SAX objects needed for a StartEvent
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        // Create a simple StartEvent (no attributes, line number 0)
        StartEvent startEvent = new StartEvent(
                mockElementPath,          // elementPath
                "testElement",            // name
                "",                       // namespaceURI
                "testElement",            // qName
                mockAttributes,           // attributes
                mockLocator);             // locator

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
