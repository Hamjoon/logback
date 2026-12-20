package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Tests for {@link StaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class StaxEventRecorder_recordEvents_1_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // Simple XML with a root element, a child element and character data.
        String xml = "<root><child>text</child></root>";

        // Set up the recorder with a dummy context.
        StaxEventRecorder recorder = new StaxEventRecorder(new ContextBase());

        // Record the events from the XML input stream.
        recorder.recordEvents(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

        // Retrieve the recorded events.
        List<StaxEventRecorder.StaxEvent> events = recorder.getEventList();

        // Basic sanity checks.
        assertNotNull("Event list must not be null", events);
        assertThat("At least a few events should have been recorded", events,
                Matchers.hasSize(Matchers.greaterThan(0)));

        // The first event should be START_DOCUMENT.
        assertEquals("First event must be START_DOCUMENT",
                StaxEventRecorder.StaxEvent.START_DOCUMENT,
                events.get(0).getEventType());

        // The last event should be END_DOCUMENT.
        assertEquals("Last event must be END_DOCUMENT",
                StaxEventRecorder.StaxEvent.END_DOCUMENT,
                events.get(events.size() - 1).getEventType());

        // Verify that a START_ELEMENT for <root> was recorded.
        boolean rootStartFound = events.stream()
                .anyMatch(e -> e.getEventType() == StaxEventRecorder.StaxEvent.START_ELEMENT
                        && e.getElementPath().toString().endsWith("root"));
        assertTrue("START_ELEMENT for <root> must be present", rootStartFound);

        // Verify that the character data "text" was recorded.
        boolean textFound = events.stream()
                .anyMatch(e -> e.getEventType() == StaxEventRecorder.StaxEvent.CHARACTERS
                        && "text".equals(e.getData()));
        assertTrue("CHARACTERS event with data \"text\" must be present", textFound);
    }
}
