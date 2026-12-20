package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_recordEvents_2_STest {

    @Test
    public void testRecordEvents() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a simple XML document and the recorder
        // ------------------------------------------------------------
        String xml = "<root><child attr=\"value\">text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        // ContextAware needed by SaxEventRecorder (origin name can be any string)
        ContextAwareImpl contextAware = new ContextAwareImpl(new ContextBase(), "test");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // ------------------------------------------------------------
        // Act – record the SAX events from the InputStream
        // ------------------------------------------------------------
        recorder.recordEvents(is);

        // ------------------------------------------------------------
        // Assert – verify the recorded event sequence and details
        // ------------------------------------------------------------
        List<SaxEvent> events = recorder.getSaxEventList();

        // Expected sequence:
        // START_DOCUMENT, START_ELEMENT(root), START_ELEMENT(child),
        // CHARACTERS(text), END_ELEMENT(child), END_ELEMENT(root), END_DOCUMENT
        assertEquals("Unexpected number of SAX events recorded", 7, events.size());

        // 0 – START_DOCUMENT
        assertEquals("First event should be START_DOCUMENT",
                SaxEvent.EventType.START_DOCUMENT, events.get(0).getEventType());

        // 1 – START_ELEMENT(root)
        SaxEvent rootStart = events.get(1);
        assertEquals("Second event should be START_ELEMENT",
                SaxEvent.EventType.START_ELEMENT, rootStart.getEventType());
        assertEquals("Root element name mismatch", "root", rootStart.getName());

        // 2 – START_ELEMENT(child)
        SaxEvent childStart = events.get(2);
        assertEquals("Third event should be START_ELEMENT",
                SaxEvent.EventType.START_ELEMENT, childStart.getEventType());
        assertEquals("Child element name mismatch", "child", childStart.getName());

        // Verify attribute on child element
        Attributes attrs = childStart.getAttributes();
        assertNotNull("Attributes object should not be null", attrs);
        assertEquals("Attribute count mismatch", 1, attrs.getLength());
        assertEquals("Attribute name mismatch", "attr", attrs.getLocalName(0));
        assertEquals("Attribute value mismatch", "value", attrs.getValue(0));

        // 3 – CHARACTERS(text)
        SaxEvent characters = events.get(3);
        assertEquals("Fourth event should be CHARACTERS",
                SaxEvent.EventType.CHARACTERS, characters.getEventType());
        assertEquals("Character data mismatch", "text", characters.getBody());

        // 4 – END_ELEMENT(child)
        SaxEvent childEnd = events.get(4);
        assertEquals("Fifth event should be END_ELEMENT",
                SaxEvent.EventType.END_ELEMENT, childEnd.getEventType());
        assertEquals("End element name mismatch", "child", childEnd.getName());

        // 5 – END_ELEMENT(root)
        SaxEvent rootEnd = events.get(5);
        assertEquals("Sixth event should be END_ELEMENT",
                SaxEvent.EventType.END_ELEMENT, rootEnd.getEventType());
        assertEquals("End element name mismatch", "root", rootEnd.getName());

        // 6 – END_DOCUMENT
        assertEquals("Last event should be END_DOCUMENT",
                SaxEvent.EventType.END_DOCUMENT, events.get(6).getEventType());
    }
}
