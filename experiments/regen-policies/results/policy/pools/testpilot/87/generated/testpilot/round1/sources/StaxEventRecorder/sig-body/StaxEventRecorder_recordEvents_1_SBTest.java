package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class StaxEventRecorder_recordEvents_1_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // Simple XML with a root element and a single empty child element.
        String xml = "<root><child attr=\"value\"/></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Create the recorder and give it a (mocked) context – the recorder expects a context.
        StaxEventRecorder recorder = new StaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);

        // Record the events from the InputStream.
        recorder.recordEvents(is);

        // Retrieve the recorded events.
        List<StaxEvent> events = recorder.getEventList();

        // Basic sanity checks.
        assertNotNull("Event list should not be null", events);
        // For the XML above we expect: START_DOCUMENT, START_ELEMENT(root),
        // START_ELEMENT(child), END_ELEMENT(child), END_ELEMENT(root), END_DOCUMENT
        assertEquals("Exactly six events should be recorded", 6, events.size());

        // Verify the sequence of event types.
        assertEquals(StaxEvent.Type.START_DOCUMENT, events.get(0).getEventType());
        assertEquals(StaxEvent.Type.START_ELEMENT, events.get(1).getEventType());
        assertEquals(StaxEvent.Type.START_ELEMENT, events.get(2).getEventType());
        assertEquals(StaxEvent.Type.END_ELEMENT,   events.get(3).getEventType());
        assertEquals(StaxEvent.Type.END_ELEMENT,   events.get(4).getEventType());
        assertEquals(StaxEvent.Type.END_DOCUMENT,  events.get(5).getEventType());

        // Verify that the element paths contain the expected element names.
        // ElementPath#toString() yields a slash‑separated path (e.g. "root/child").
        assertThat(events.get(1).getElementPath().toString(), Matchers.containsString("root"));
        assertThat(events.get(2).getElementPath().toString(), Matchers.containsString("child"));
    }
}
