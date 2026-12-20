package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_endElement_7_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // ------------------------------------------------------------
        // Arrange: create a SaxEventInterpreter with all required args
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // RuleStore, ElementPath and the event list are internal collaborators.
        // For the purpose of this unit test we can safely use mocks / simple
        // concrete instances because the method under test (endElement) does
        // not interact with them.
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                mockRuleStore,
                mockElementPath,
                eventList
        );

        // ------------------------------------------------------------
        // Create a mock Locator and an EndEvent that carries it
        // ------------------------------------------------------------
        Locator mockLocator = Mockito.mock(Locator.class);
        String ns = "http://example.com/ns";
        String local = "testLocal";
        String qName = "test:qName";

        // EndEvent's constructor is package‑private, therefore we use reflection
        // to instantiate it without changing its visibility.
        Constructor<EndEvent> ctor = EndEvent.class
                .getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
        ctor.setAccessible(true);
        EndEvent endEvent = ctor.newInstance(ns, local, qName, mockLocator);

        // ------------------------------------------------------------
        // Act: invoke the method under test
        // ------------------------------------------------------------
        interpreter.endElement(endEvent);

        // ------------------------------------------------------------
        // Assert 1: the document locator field must have been set to the mock locator
        // ------------------------------------------------------------
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("documentLocator");
        locatorField.setAccessible(true);
        Object locatorValue = locatorField.get(interpreter);
        assertSame("Document locator should be set to the event's locator", mockLocator, locatorValue);

        // ------------------------------------------------------------
        // Assert 2: the internal event list must contain exactly one EndEvent with the same data
        // ------------------------------------------------------------
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> storedEvents = (List<Object>) eventListField.get(interpreter);
        assertEquals("Event list should contain exactly one event", 1, storedEvents.size());
        assertTrue("The stored event should be an EndEvent", storedEvents.get(0) instanceof EndEvent);
        EndEvent storedEvent = (EndEvent) storedEvents.get(0);
        assertEquals("Namespace URI should be preserved", ns, storedEvent.namespaceURI);
        assertEquals("Local name should be preserved", local, storedEvent.localName);
        assertEquals("Qualified name should be preserved", qName, storedEvent.qName);
        assertSame("Locator should be preserved in the stored event", mockLocator, storedEvent.locator);
    }
}
