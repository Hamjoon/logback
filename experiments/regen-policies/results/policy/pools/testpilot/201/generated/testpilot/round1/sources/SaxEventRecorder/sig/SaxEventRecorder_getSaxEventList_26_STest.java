package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_26_STest {

    @Test
    public void testGetSaxEventList() {
        // Arrange: create recorder and give it a context (required by the implementation)
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new Context());

        // Act: feed a simple sequence of SAX events
        String elementName = "testElement";
        String text = "some text";

        // start element
        recorder.startElement("", elementName, elementName, new AttributesImpl());

        // characters
        recorder.characters(text.toCharArray(), 0, text.length());

        // end element
        recorder.endElement("", elementName, elementName);

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Assert: we should have exactly three events in the correct order
        assertEquals("There should be three recorded events", 3, events.size());

        // 1st event – START_ELEMENT
        SaxEvent startEvent = events.get(0);
        assertEquals("First event should be START_ELEMENT",
                SaxEvent.EventType.START_ELEMENT, startEvent.getEventType());
        assertEquals("Element name should match", elementName, startEvent.getName());

        // 2nd event – CHARACTERS
        SaxEvent charEvent = events.get(1);
        assertEquals("Second event should be CHARACTERS",
                SaxEvent.EventType.CHARACTERS, charEvent.getEventType());
        assertEquals("Character data should match", text, charEvent.getBody());

        // 3rd event – END_ELEMENT
        SaxEvent endEvent = events.get(2);
        assertEquals("Third event should be END_ELEMENT",
                SaxEvent.EventType.END_ELEMENT, endEvent.getEventType());
        assertEquals("Element name should match", elementName, endEvent.getName());
    }
}
