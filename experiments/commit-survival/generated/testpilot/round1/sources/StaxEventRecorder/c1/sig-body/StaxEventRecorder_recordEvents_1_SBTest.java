package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import javax.xml.stream.XMLStreamConstants;

/**
 * Tests for {@link StaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class StaxEventRecorder_recordEvents_1_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // a tiny but well‑formed Logback configuration XML
        String xml = ""
                + "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "    <encoder>"
                + "      <pattern>%msg%n</pattern>"
                + "    </encoder>"
                + "  </appender>"
                + "</configuration>";

        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        // StaxEventRecorder needs a non‑null context; ContextBase is a simple implementation.
        StaxEventRecorder recorder = new StaxEventRecorder();
        recorder.setContext(new ContextBase());

        // invoke the method under test
        recorder.recordEvents(is);

        // verify that events have been recorded
        List<StaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null", events);
        assertThat("At least one event should have been recorded", events.size(),
                Matchers.greaterThan(0));

        // first event should be START_DOCUMENT
        StaxEvent first = events.get(0);
        assertEquals("First event must be START_DOCUMENT",
                XMLStreamConstants.START_DOCUMENT, first.getEventType());

        // there must be a START_ELEMENT for the root <configuration> element
        boolean foundConfigurationStart = events.stream()
                .anyMatch(e -> e.getEventType() == XMLStreamConstants.START_ELEMENT
                        && "configuration".equals(e.getElementPath().getLastElementName()));
        assertTrue("A START_ELEMENT for <configuration> should be present", foundConfigurationStart);
    }
}
