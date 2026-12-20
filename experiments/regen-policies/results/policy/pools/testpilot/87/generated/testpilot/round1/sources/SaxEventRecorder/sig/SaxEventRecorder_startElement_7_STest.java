package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_7_STest {

    @Test
    public void testStartElement() {
        // Arrange: create a recorder with a dummy context
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase());

        // Mock an Attributes instance (empty attribute list)
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // Act: invoke the method under test
        recorder.startElement("", "myElement", "myElement", attrs);

        // Assert 1 – the element path must contain the new element
        ElementPath elementPath = recorder.getElementPath();
        assertEquals("ElementPath should contain exactly one element", 1, elementPath.size());
        assertEquals("The element on the path must be the one we started", "myElement", elementPath.peek());

        // Assert 2 – a SaxEvent must have been recorded with the correct data
        List<?> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        Object rawEvent = events.get(0);
        assertTrue("Recorded event must be a SaxEvent", rawEvent instanceof SaxEvent);
        SaxEvent event = (SaxEvent) rawEvent;

        assertEquals("Event type must be START_ELEMENT", SaxEvent.Type.START_ELEMENT, event.getType());
        assertEquals("Namespace URI must be the one supplied", "", event.getNamespaceURI());
        assertEquals("Local name must be the one supplied", "myElement", event.getLocalName());
        assertEquals("qName must be the one supplied", "myElement", event.getQname());
        assertSame("Attributes object must be the one supplied", attrs, event.getAttributes());
    }
}
