package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_populateSaxEventRecorder_14_STest {

    @Test
    public void testPopulateSaxEventRecorder() throws Exception {
        // a minimal but well‑formed Logback configuration fragment
        String xml = "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>"
                + "</configuration>";

        InputSource inputSource = new InputSource(new StringReader(xml));

        // use a concrete configurator (JoranConfigurator) instead of the abstract GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(new ContextBase());

        // invoke the method under test
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        assertNotNull("Recorder must not be null", recorder);

        // retrieve the recorded SAX events
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list must not be null", events);
        // we expect: start‑document, start‑element(configuration), start‑element(appender),
        // end‑element(appender), end‑element(configuration), end‑document
        assertEquals("Exactly six SAX events should be recorded", 6, events.size());

        // 0 – start document
        assertEquals("First event must be START_DOCUMENT",
                SaxEvent.START_DOCUMENT, events.get(0).getType());

        // 1 – start element <configuration>
        assertEquals("Second event must be START_ELEMENT",
                SaxEvent.START_ELEMENT, events.get(1).getType());
        assertEquals("Element name must be 'configuration'",
                "configuration", events.get(1).getName());

        // 2 – start element <appender .../>
        assertEquals("Third event must be START_ELEMENT",
                SaxEvent.START_ELEMENT, events.get(2).getType());
        assertEquals("Element name must be 'appender'",
                "appender", events.get(2).getName());

        // 3 – end element </appender>
        assertEquals("Fourth event must be END_ELEMENT",
                SaxEvent.END_ELEMENT, events.get(3).getType());
        assertEquals("Element name must be 'appender'",
                "appender", events.get(3).getName());

        // 4 – end element </configuration>
        assertEquals("Fifth event must be END_ELEMENT",
                SaxEvent.END_ELEMENT, events.get(4).getType());
        assertEquals("Element name must be 'configuration'",
                "configuration", events.get(4).getName());

        // 5 – end document
        assertEquals("Sixth event must be END_DOCUMENT",
                SaxEvent.END_DOCUMENT, events.get(5).getType());
    }
}
