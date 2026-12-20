package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_7_STest {

    @Test
    public void testStartElement() {
        // Arrange: create recorder with a context (required for internal logging)
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Mock an Attributes instance with two attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(2);

        // first attribute
        Mockito.when(attrs.getURI(0)).thenReturn("http://example.com/ns");
        Mockito.when(attrs.getLocalName(0)).thenReturn("attr1");
        Mockito.when(attrs.getQName(0)).thenReturn("attr1");
        Mockito.when(attrs.getValue(0)).thenReturn("value1");

        // second attribute
        Mockito.when(attrs.getURI(1)).thenReturn("");
        Mockito.when(attrs.getLocalName(1)).thenReturn("attr2");
        Mockito.when(attrs.getQName(1)).thenReturn("attr2");
        Mockito.when(attrs.getValue(1)).thenReturn("value2");

        // Act: invoke the method under test
        String namespaceURI = "http://example.com/ns";
        String localName = "myElement";
        String qName = "myElement";
        recorder.startElement(namespaceURI, localName, qName, attrs);

        // Assert: a single StartEvent should have been recorded
        List<SaxEvent> events = recorder.getEventList();
        assertEquals("Exactly one event should be recorded", 1, events.size());
        assertTrue("Recorded event should be a StartEvent", events.get(0) instanceof StartEvent);

        StartEvent startEvent = (StartEvent) events.get(0);
        assertEquals("Namespace URI should be recorded", namespaceURI, startEvent.getNamespaceURI());
        assertEquals("Local name should be recorded", localName, startEvent.getLocalName());
        assertEquals("Qualified name should be recorded", qName, startEvent.getQName());

        // Verify that the attributes are correctly copied into the event
        Attributes recordedAttrs = startEvent.getAttributes();
        assertEquals("Two attributes should be recorded", 2, recordedAttrs.getLength());

        // attribute 0
        assertEquals("URI of first attribute", "http://example.com/ns", recordedAttrs.getURI(0));
        assertEquals("Local name of first attribute", "attr1", recordedAttrs.getLocalName(0));
        assertEquals("QName of first attribute", "attr1", recordedAttrs.getQName(0));
        assertEquals("Value of first attribute", "value1", recordedAttrs.getValue(0));

        // attribute 1
        assertEquals("URI of second attribute", "", recordedAttrs.getURI(1));
        assertEquals("Local name of second attribute", "attr2", recordedAttrs.getLocalName(1));
        assertEquals("QName of second attribute", "attr2", recordedAttrs.getQName(1));
        assertEquals("Value of second attribute", "value2", recordedAttrs.getValue(1));

        // The element path maintained by the recorder should now contain the new element
        ElementPath path = recorder.getElementPath();
        assertEquals("Element path should contain exactly one element", 1, path.size());
        assertEquals("Element path's first element should be the started element's local name",
                localName, path.get(0).getLocalName());
    }
}
