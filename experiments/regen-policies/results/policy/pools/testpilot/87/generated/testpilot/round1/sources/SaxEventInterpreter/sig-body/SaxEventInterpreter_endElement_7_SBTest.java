package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_endElement_7_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // Arrange: create a context and the interpreter under test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(new ContextBase());

        // Create a mock Locator and an EndEvent that carries it
        Locator mockLocator = Mockito.mock(Locator.class);
        String ns = "http://example.com/ns";
        String local = "testLocal";
        String qName = "test:qName";
        EndEvent endEvent = new EndEvent(ns, local, qName, mockLocator);

        // Act: invoke the method under test
        interpreter.endElement(endEvent);

        // Assert 1: the document locator field must have been set to the mock locator
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("documentLocator");
        locatorField.setAccessible(true);
        Object locatorValue = locatorField.get(interpreter);
        assertSame("Document locator should be set to the event's locator", mockLocator, locatorValue);

        // Assert 2: the internal event list must contain exactly one EndEvent with the same data
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) eventListField.get(interpreter);
        assertEquals("Event list should contain exactly one event", 1, eventList.size());
        assertTrue("The stored event should be an EndEvent", eventList.get(0) instanceof EndEvent);
        EndEvent storedEvent = (EndEvent) eventList.get(0);
        assertEquals("Namespace URI should be preserved", ns, storedEvent.namespaceURI);
        assertEquals("Local name should be preserved", local, storedEvent.localName);
        assertEquals("Qualified name should be preserved", qName, storedEvent.qName);
        assertSame("Locator should be preserved in the stored event", mockLocator, storedEvent.locator);
    }
}
