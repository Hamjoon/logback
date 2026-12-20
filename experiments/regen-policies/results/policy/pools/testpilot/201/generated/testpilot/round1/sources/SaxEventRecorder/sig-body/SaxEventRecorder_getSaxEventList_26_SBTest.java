package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_26_SBTest {

    @Test
    public void testGetSaxEventList() throws Exception {
        // Arrange: create a recorder and give it a context (required by the base class)
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new Context());

        // Prepare dummy attributes for the startElement call
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        // Act: fire a simple sequence of SAX events
        recorder.startElement("", "test", "test", attrs);
        String body = "content";
        recorder.characters(body.toCharArray(), 0, body.length());
        recorder.endElement("", "test", "test");

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Assert: the list contains exactly the three events we emitted
        assertEquals("There should be three recorded events", 3, events.size());

        // Verify the start event
        SaxEvent startEvent = events.get(0);
        assertEquals("Start event type mismatch", SaxEvent.START, startEvent.getType());
        assertEquals("Start event name mismatch", "test", startEvent.getName());
        // The attributes we supplied should be present
        Attributes recordedAttrs = startEvent.getAttributes();
        assertNotNull("Attributes should not be null on start event", recordedAttrs);
        assertEquals("Attribute count mismatch", 1, recordedAttrs.getLength());
        assertEquals("Attribute value mismatch", "value", recordedAttrs.getValue("attr"));

        // Verify the body (character data) event
        SaxEvent bodyEvent = events.get(1);
        assertEquals("Body event type mismatch", SaxEvent.BODY, bodyEvent.getType());
        assertEquals("Body content mismatch", body, bodyEvent.getBody());

        // Verify the end event
        SaxEvent endEvent = events.get(2);
        assertEquals("End event type mismatch", SaxEvent.END, endEvent.getType());
        assertEquals("End event name mismatch", "test", endEvent.getName());
    }
}
