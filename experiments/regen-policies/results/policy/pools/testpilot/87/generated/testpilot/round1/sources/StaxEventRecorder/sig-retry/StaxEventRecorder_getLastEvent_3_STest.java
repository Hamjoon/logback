package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class StaxEventRecorder_getLastEvent_3_STest {

    @Test
    public void testGetLastEvent() throws JoranException, SAXException {
        // Arrange – create a recorder with a (mocked) context
        Context mockContext = Mockito.mock(Context.class);
        StaxEventRecorder recorder = new StaxEventRecorder(mockContext);

        // Initially there is no event
        assertNull("No event should be recorded before any XML callbacks", recorder.getLastEvent());

        // Act – record a start‑element event
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        // StaxEventRecorder implements the SAX ContentHandler interface, therefore we use the
        // full SAX startElement signature.
        recorder.startElement("", "", "testElement", attrs);

        // Assert – the last event is the start‑element we just added
        StaxEventRecorder.Event last = recorder.getLastEvent();
        assertNotNull("Last event must not be null after startElement", last);
        assertEquals("Event type should be START_ELEMENT",
                StaxEventRecorder.Event.Type.START_ELEMENT, last.getEventType());
        assertEquals("Element name should match", "testElement", last.getName());

        // Act – record character data
        String text = "some text";
        recorder.characters(text.toCharArray(), 0, text.length());

        // Assert – the last event is now a CHARACTERS event with the correct text
        last = recorder.getLastEvent();
        assertNotNull("Last event must not be null after characters", last);
        assertEquals("Event type should be CHARACTERS",
                StaxEventRecorder.Event.Type.CHARACTERS, last.getEventType());
        assertEquals("Character data should match", text, last.getText());

        // Act – record an end‑element event
        recorder.endElement("", "", "testElement");

        // Assert – the last event is the end‑element we just added
        last = recorder.getLastEvent();
        assertNotNull("Last event must not be null after endElement", last);
        assertEquals("Event type should be END_ELEMENT",
                StaxEventRecorder.Event.Type.END_ELEMENT, last.getEventType());
        assertEquals("Element name should match", "testElement", last.getName());
    }
}
