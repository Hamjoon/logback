package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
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

        // Record the events – StaxEventRecorder now requires a Context
        StaxEventRecorder recorder = new StaxEventRecorder(new ContextBase());
        recorder.recordEvents(input);

        // Retrieve the recorded events
        List<StaxEvent> events = recorder.getEventList();

        // Basic sanity checks
        assertNotNull("Event list should not be null", events);
        // For a document with only a root element we expect:
        // START_DOCUMENT, START_ELEMENT(configuration), END_ELEMENT(configuration), END_DOCUMENT
        assertEquals("There should be exactly 4 events", 4, events.size());

        // Verify that the element name of the start and end element events is "configuration"
        // The first element event (index 1) is the start element
        assertEquals("Start element name should be 'configuration'",
                "configuration", events.get(1).getElementPath().getLastElementName());

        // The second element event (index 2) is the end element
        assertEquals("End element name should be 'configuration'",
                "configuration", events.get(2).getElementPath().getLastElementName());
    }
}
