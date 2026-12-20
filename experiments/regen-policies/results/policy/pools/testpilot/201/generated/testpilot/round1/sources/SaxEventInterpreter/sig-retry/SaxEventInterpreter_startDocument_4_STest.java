package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_STest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create the collaborators required by the SaxEventInterpreter constructor
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        // Create the interpreter with the mocked collaborators and the mutable event list
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                eventList
        );

        // Act: invoke the method under test
        interpreter.startDocument();

        // Assert: the interpreter must have recorded exactly one event,
        // which is a StartEvent whose element name is "configuration".
        // The event list is a private field, so we obtain it via reflection.
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventListField.get(interpreter);

        assertNotNull("Event list should not be null", events);
        assertEquals("Exactly one event should be recorded after startDocument()", 1, events.size());

        SaxEvent first = events.get(0);
        assertTrue("The recorded event should be a StartEvent", first instanceof StartEvent);

        // Verify the element name of the StartEvent
        Field nameField = StartEvent.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String elementName = (String) nameField.get(first);
        assertEquals("The StartEvent name should be 'configuration'", "configuration", elementName);
    }
}
