package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_populateSaxEventRecorder_14_STest {

    @Test
    public void testPopulateSaxEventRecorder() throws Exception {
        // a minimal but well‑formed Logback configuration fragment
        String xml = "<configuration>"
                   + "  <appender name='STDOUT' class='ch.qos.logback.core.ConsoleAppender'/>"
                   + "</configuration>";

        InputSource source = new InputSource(new StringReader(xml));

        // JoranConfigurator is a concrete subclass of GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(Mockito.mock(Context.class));

        // invoke the method under test
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        assertNotNull("Recorder should not be null", recorder);

        // retrieve the recorded SAX events
        List<SaxEvent> events = recorder.getSaxEvents();
        assertNotNull("Events list should not be null", events);
        assertThat("There should be a reasonable number of events", events.size(), greaterThanOrEqualTo(5));

        // ---- verify the event sequence (ignoring whitespace character events) ----
        int idx = 0;

        // START_DOCUMENT
        assertEquals("First event must be START_DOCUMENT",
                SaxEvent.EventType.START_DOCUMENT, events.get(idx).getEventType());
        idx++;

        // START_ELEMENT <configuration>
        while (idx < events.size() && events.get(idx).getEventType() == SaxEvent.EventType.CHARACTERS) {
            idx++; // skip possible whitespace
        }
        assertEquals("Next event must be START_ELEMENT for <configuration>",
                SaxEvent.EventType.START_ELEMENT, events.get(idx).getEventType());
        assertEquals("Element name should be 'configuration'", "configuration", events.get(idx).getName());
        idx++;

        // START_ELEMENT <appender>
        while (idx < events.size() && events.get(idx).getEventType() == SaxEvent.EventType.CHARACTERS) {
            idx++;
        }
        assertEquals("Next event must be START_ELEMENT for <appender>",
                SaxEvent.EventType.START_ELEMENT, events.get(idx).getEventType());
        assertEquals("Element name should be 'appender'", "appender", events.get(idx).getName());
        idx++;

        // END_ELEMENT </appender>
        while (idx < events.size() && events.get(idx).getEventType() == SaxEvent.EventType.CHARACTERS) {
            idx++;
        }
        assertEquals("Next event must be END_ELEMENT for </appender>",
                SaxEvent.EventType.END_ELEMENT, events.get(idx).getEventType());
        assertEquals("Element name should be 'appender'", "appender", events.get(idx).getName());
        idx++;

        // END_ELEMENT </configuration>
        while (idx < events.size() && events.get(idx).getEventType() == SaxEvent.EventType.CHARACTERS) {
            idx++;
        }
        assertEquals("Next event must be END_ELEMENT for </configuration>",
                SaxEvent.EventType.END_ELEMENT, events.get(idx).getEventType());
        assertEquals("Element name should be 'configuration'", "configuration", events.get(idx).getName());
        idx++;

        // END_DOCUMENT
        while (idx < events.size() && events.get(idx).getEventType() == SaxEvent.EventType.CHARACTERS) {
            idx++;
        }
        assertEquals("Final event must be END_DOCUMENT",
                SaxEvent.EventType.END_DOCUMENT, events.get(idx).getEventType());
    }
}
