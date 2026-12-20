package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import ch.qos.logback.core.joran.event.stax.StaxEvent.Type;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class StaxEventRecorder_recordEvents_1_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // Prepare a minimal XML document
        String xml = "<configuration></configuration>";
        InputStream input = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Record the events
        StaxEventRecorder recorder = new StaxEventRecorder();
        recorder.recordEvents(input);

        // Retrieve the recorded events
        List<StaxEvent> events = recorder.getEventList();

        // Basic sanity checks
        assertNotNull("Event list should not be null", events);
        // For a document with only a root element we expect:
        // START_DOCUMENT, START_ELEMENT(configuration), END_ELEMENT(configuration), END_DOCUMENT
        assertEquals("There should be exactly 4 events", 4, events.size());

        // Verify the sequence of event types
        assertEquals("First event should be START_DOCUMENT", Type.START_DOCUMENT, events.get(0).getEventType());
        assertEquals("Second event should be START_ELEMENT", Type.START_ELEMENT, events.get(1).getEventType());
        assertEquals("Third event should be END_ELEMENT", Type.END_ELEMENT, events.get(2).getEventType());
        assertEquals("Fourth event should be END_DOCUMENT", Type.END_DOCUMENT, events.get(3).getEventType());

        // Verify that the element name of the start and end element events is "configuration"
        assertEquals("Start element name should be 'configuration'",
                "configuration", events.get(1).getElementPath().getLastElementName());
        assertEquals("End element name should be 'configuration'",
                "configuration", events.get(2).getElementPath().getLastElementName());
    }
}
