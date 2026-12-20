package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_11_STest {

    @Test
    public void testGetLastEvent() {
        // Arrange: create a recorder with a dummy ContextAware
        ContextBase context = new ContextBase();
        ContextAwareImpl contextAware = new ContextAwareImpl(context, "test-recorder");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Initially no events have been recorded
        assertNull("Last event should be null before any recording", recorder.getLastEvent());

        // Act: record a start element
        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        recorder.startElement("", "", "root", attrs);

        // Assert: the last event is the start element
        assertNotNull("Last event should not be null after startElement", recorder.getLastEvent());
        assertEquals("Last event type should be START_ELEMENT",
                SaxEvent.START_ELEMENT, recorder.getLastEvent().getType());

        // Act: record an end element
        recorder.endElement("", "", "root");

        // Assert: the last event is now the end element
        assertNotNull("Last event should not be null after endElement", recorder.getLastEvent());
        assertEquals("Last event type should be END_ELEMENT",
                SaxEvent.END_ELEMENT, recorder.getLastEvent().getType());
    }
}
