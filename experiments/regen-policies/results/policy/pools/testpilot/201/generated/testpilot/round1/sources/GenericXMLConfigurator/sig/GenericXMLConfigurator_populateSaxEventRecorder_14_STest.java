package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.joran.spi.JoranException;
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

        // GenericXMLConfigurator needs a Context; a mock is sufficient for this test
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(Mockito.mock(Context.class));

        // invoke the method under test
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        assertNotNull("Recorder should not be null", recorder);

        // retrieve the recorded SAX events
        List<SaxEvent> events = recorder.getSaxEvents();
        assertThat("There should be a reasonable number of events", events.size(), greaterThanOrEqualTo(5));

        // ---- verify the event sequence (ignoring whitespace character events) ----
        int idx = 0;

        // START_DOCUMENT
        assertEquals("First event must be START_DOCUMENT", SaxEvent.START_DOCUMENT, events.get(idx).getType());
        idx++;

        // START_ELEMENT <configuration>
        while (idx < events.size() && events.get(idx).getType() == SaxEvent.CHARACTERS) {
            idx++; // skip possible whitespace
        }
        assertEquals("Next event must be START_ELEMENT for <configuration>", SaxEvent.START_ELEMENT, events.get(idx).getType());
        assertEquals("Element name should be 'configuration'", "configuration", events.get(idx).getName());
        idx++;

        // START_ELEMENT <appender>
        while (idx < events.size() && events.get(idx).getType() == SaxEvent.CHARACTERS) {
            idx++;
        }
        assertEquals("Next event must be START_ELEMENT for <appender>", SaxEvent.START_ELEMENT, events.get(idx).getType());
        assertEquals("Element name should be 'appender'", "appender", events.get(idx).getName());
        idx++;

        // END_ELEMENT </appender>
        while (idx < events.size() && events.get(idx).getType() == SaxEvent.CHARACTERS) {
            idx++;
        }
        assertEquals("Next event must be END_ELEMENT for </appender>", SaxEvent.END_ELEMENT, events.get(idx).getType());
        assertEquals("Element name should be 'appender'", "appender", events.get(idx).getName());
        idx++;

        // END_ELEMENT </configuration>
        while (idx < events.size() && events.get(idx).getType() == SaxEvent.CHARACTERS) {
            idx++;
        }
        assertEquals("Next event must be END_ELEMENT for </configuration>", SaxEvent.END_ELEMENT, events.get(idx).getType());
        assertEquals("Element name should be 'configuration'", "configuration", events.get(idx).getName());
        idx++;

        // END_DOCUMENT
        while (idx < events.size() && events.get(idx).getType() == SaxEvent.CHARACTERS) {
            idx++;
        }
        assertEquals("Final event must be END_DOCUMENT", SaxEvent.END_DOCUMENT, events.get(idx).getType());
    }
}
