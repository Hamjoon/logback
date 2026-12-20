package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_25_STest {

    @Test
    public void testGetSaxEventList() {
        // Arrange: create a recorder with a minimal context
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Act: record a simple XML fragment <root>hello</root>
        recorder.start();                     // begin recording
        Attributes emptyAttrs = new AttributesImpl(); // no attributes
        recorder.startElement("", "root", "root", emptyAttrs);
        recorder.characters("hello".toCharArray(), 0, "hello".length());
        recorder.endElement("", "root", "root");
        recorder.stop();                      // finish recording

        // Retrieve the recorded events
        List<SaxEventRecorder.SaxEvent> events = recorder.getSaxEventList();

        // Assert: we should have exactly three events (start, text, end)
        assertEquals("There should be three recorded events", 3, events.size());

        // Verify the type of each event
        assertTrue("First event must be a StartEvent",
                events.get(0) instanceof SaxEventRecorder.StartEvent);
        assertTrue("Second event must be a TextEvent",
                events.get(1) instanceof SaxEventRecorder.TextEvent);
        assertTrue("Third event must be an EndEvent",
                events.get(2) instanceof SaxEventRecorder.EndEvent);

        // Verify the element name recorded in the start and end events
        SaxEventRecorder.StartEvent startEvent = (SaxEventRecorder.StartEvent) events.get(0);
        assertEquals("Element name of start event should be 'root'",
                "root", startEvent.getElementPath().getElementName());

        SaxEventRecorder.EndEvent endEvent = (SaxEventRecorder.EndEvent) events.get(2);
        assertEquals("Element name of end event should be 'root'",
                "root", endEvent.getElementPath().getElementName());

        // Verify the text captured in the TextEvent
        SaxEventRecorder.TextEvent textEvent = (SaxEventRecorder.TextEvent) events.get(1);
        assertEquals("Text content should match", "hello", textEvent.getText());
    }
}
