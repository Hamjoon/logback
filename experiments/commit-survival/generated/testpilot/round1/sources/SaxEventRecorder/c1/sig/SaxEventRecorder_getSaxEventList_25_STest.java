package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_25_STest {

    @Test
    public void testGetSaxEventList() {
        // Arrange: create a recorder with a dummy ContextAware
        ContextAwareImpl contextAware = new ContextAwareImpl(new ContextBase());
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Act: feed a simple XML fragment: <root>hello</root>
        String qName = "root";
        Attributes emptyAttrs = new AttributesImpl();

        // start element <root>
        recorder.startElement("", "", qName, emptyAttrs);

        // characters "hello"
        char[] chars = "hello".toCharArray();
        recorder.characters(chars, 0, chars.length);

        // end element </root>
        recorder.endElement("", "", qName);

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Assert: three events recorded in the correct order and with correct types
        assertNotNull("Event list should not be null", events);
        assertEquals("Exactly three events should be recorded", 3, events.size());

        SaxEvent startEvent = events.get(0);
        SaxEvent charactersEvent = events.get(1);
        SaxEvent endEvent = events.get(2);

        // Verify event types
        assertEquals("First event should be START_ELEMENT",
                SaxEvent.EventType.START_ELEMENT, startEvent.getEventType());
        assertEquals("Second event should be CHARACTERS",
                SaxEvent.EventType.CHARACTERS, charactersEvent.getEventType());
        assertEquals("Third event should be END_ELEMENT",
                SaxEvent.EventType.END_ELEMENT, endEvent.getEventType());

        // Verify element name for start and end events
        assertEquals("Start event element name", qName, startEvent.getElementPath().getLastElementName());
        assertEquals("End event element name", qName, endEvent.getElementPath().getLastElementName());

        // Verify character data
        assertEquals("Character data should match", "hello", charactersEvent.getBody());
    }
}
