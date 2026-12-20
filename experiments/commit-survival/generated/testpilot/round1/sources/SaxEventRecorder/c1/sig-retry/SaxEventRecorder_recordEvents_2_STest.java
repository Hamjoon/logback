package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_recordEvents_2_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // a tiny but well‑formed Logback configuration fragment
        String xml = ""
                + "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "    <encoder>"
                + "      <pattern>%msg%n</pattern>"
                + "    </encoder>"
                + "  </appender>"
                + "</configuration>";

        // prepare the recorder – the current Logback API requires a Context in the constructor
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // feed the XML via an InputSource
        InputSource source = new InputSource(new StringReader(xml));
        recorder.recordEvents(source);

        // obtain the recorded SAX events
        List<SaxEvent> events = recorder.getSaxEventList();

        // basic sanity checks
        assertNotNull("Event list must not be null", events);
        assertFalse("Event list must contain events", events.isEmpty());

        // the first event should be START_DOCUMENT
        SaxEvent first = events.get(0);
        assertEquals("First event must be START_DOCUMENT",
                SaxEvent.Type.START_DOCUMENT, first.getEventType());

        // there must be a START_ELEMENT for the root element <configuration>
        boolean hasConfigurationStart = events.stream()
                .anyMatch(e -> e.getEventType() == SaxEvent.Type.START_ELEMENT
                        && "configuration".equals(e.getName()));
        assertTrue("Should contain a START_ELEMENT for <configuration>", hasConfigurationStart);

        // and a START_ELEMENT for the nested <appender> element
        boolean hasAppenderStart = events.stream()
                .anyMatch(e -> e.getEventType() == SaxEvent.Type.START_ELEMENT
                        && "appender".equals(e.getName()));
        assertTrue("Should contain a START_ELEMENT for <appender>", hasAppenderStart);

        // the last event should be END_DOCUMENT
        SaxEvent last = events.get(events.size() - 1);
        assertEquals("Last event must be END_DOCUMENT",
                SaxEvent.Type.END_DOCUMENT, last.getEventType());
    }
}
