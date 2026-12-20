package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link SaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class SaxEventRecorder_recordEvents_2_SBTest {

    @Test
    public void testRecordEvents() throws JoranException {
        // a minimal but well‑formed Logback configuration XML
        String xml = "<configuration>" +
                     "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">" +
                     "    <encoder>" +
                     "      <pattern>%msg%n</pattern>" +
                     "    </encoder>" +
                     "  </appender>" +
                     "</configuration>";

        InputStream is = new ByteArrayInputStream(xml.getBytes());

        // SaxEventRecorder requires a Context; ContextBase is a simple implementation.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // The method under test – it should parse the XML and record SAX events.
        recorder.recordEvents(is);

        // Verify that events have been recorded.
        List<SaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null", events);
        assertThat("At least one event should have been recorded", events, not(empty()));

        // The recorded events should contain a start‑element for <configuration>.
        // We avoid relying on SaxEvent's internal API (getName/getType) and instead
        // look for the element name in the event's string representation.
        boolean hasConfigurationStart = events.stream()
                .anyMatch(e -> e.toString().contains("<configuration"));
        assertTrue("Recorded events must contain a start element named 'configuration'",
                hasConfigurationStart);
    }
}
