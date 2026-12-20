package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Tests for {@link StaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class StaxEventRecorder_recordEvents_1_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // A tiny but well‑formed XML document that Logback can parse.
        String xml = ""
                + "<configuration>"
                + "  <appender name=\"FILE\" class=\"ch.qos.logback.core.FileAppender\"/>"
                + "</configuration>";

        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up the recorder with a dummy context (required by ContextAwareBase).
        StaxEventRecorder recorder = new StaxEventRecorder();
        recorder.setContext(new ContextBase());

        // The method under test – it should parse the XML without throwing.
        recorder.recordEvents(is);

        // Verify that events have been recorded.
        List<StaxEvent> events = recorder.getEvents();
        assertThat("Recorder should have captured at least one event", events, hasSize(greaterThan(0)));

        // The first event must correspond to the <configuration> start element.
        StaxEvent first = events.get(0);
        assertThat(first.getElementPath().toString(), containsString("configuration"));

        // There should be a second event for the <appender> start element.
        // (Depending on the implementation, the end‑element events may also be present;
        // we only assert that an appender start element exists somewhere in the list.)
        boolean hasAppender = events.stream()
                .anyMatch(e -> e.getElementPath().toString().contains("appender"));
        assertTrue("Recorder should have captured an <appender> element", hasAppender);
    }
}
