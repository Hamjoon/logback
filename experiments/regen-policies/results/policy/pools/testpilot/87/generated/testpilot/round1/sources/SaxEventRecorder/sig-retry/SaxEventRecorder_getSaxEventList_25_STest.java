package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_getSaxEventList_25_STest {

    @Test
    public void testGetSaxEventList() {
        // Arrange – create a recorder with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Act – feed a simple element with character data
        Attributes attrs = new AttributesImpl(); // empty attribute list
        // SaxEventRecorder.startElement expects (namespaceURI, localName, qName, attributes)
        recorder.startElement("", "testElement", "testElement", attrs); // <testElement>
        String body = "some text";
        recorder.characters(body.toCharArray(), 0, body.length()); // character data
        // SaxEventRecorder.endElement expects (namespaceURI, localName, qName)
        recorder.endElement("", "testElement", "testElement"); // </testElement>

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Assert – the list should contain exactly three events (start, body, end)
        assertNotNull(events);
        assertThat(events, hasSize(3));

        // Verify the start event
        SaxEvent startEvent = events.get(0);
        assertEquals("testElement", startEvent.getName());

        // Verify the body event contains the expected text
        SaxEvent bodyEvent = events.get(1);
        assertEquals(body, bodyEvent.getBody());

        // Verify the end event
        SaxEvent endEvent = events.get(2);
        assertEquals("testElement", endEvent.getName());
    }
}
