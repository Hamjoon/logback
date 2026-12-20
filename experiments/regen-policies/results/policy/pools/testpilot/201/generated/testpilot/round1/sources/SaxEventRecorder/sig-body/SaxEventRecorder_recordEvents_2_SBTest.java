package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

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

        // SaxEventRecorder has a no‑arg constructor; it creates its own ContextAwareImpl internally.
        SaxEventRecorder recorder = new SaxEventRecorder();

        // The method under test – it should parse the XML and record SAX events.
        recorder.recordEvents(is);

        // Verify that events have been recorded.
        List<SaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null", events);
        assertThat("At least one event should have been recorded", events, not(empty()));

        // The first start‑element event should be the <configuration> element.
        boolean hasConfigurationStart = events.stream()
                .anyMatch(e -> "configuration".equals(e.getName()) && e.getType() == SaxEvent.START_ELEMENT);
        assertTrue("Recorded events must contain a start element named 'configuration'", hasConfigurationStart);
    }
}
