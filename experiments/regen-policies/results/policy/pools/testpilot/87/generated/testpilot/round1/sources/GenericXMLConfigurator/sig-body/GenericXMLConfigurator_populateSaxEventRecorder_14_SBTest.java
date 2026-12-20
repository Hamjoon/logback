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

public class GenericXMLConfigurator_populateSaxEventRecorder_14_SBTest {

    @Test
    public void testPopulateSaxEventRecorder() throws JoranException {
        // Simple XML to be parsed
        String xml = "<root><child/></root>";
        InputSource source = new InputSource(new StringReader(xml));

        // Prepare a Logback context
        ContextBase context = new ContextBase();

        // Create the configurator and inject the context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Invoke the method under test
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);

        // Basic sanity checks
        assertNotNull("Recorder must not be null", recorder);

        // Retrieve the recorded SAX events
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list must not be null", events);

        // Expected sequence for the XML above:
        // START_DOCUMENT, START_ELEMENT(root), START_ELEMENT(child),
        // END_ELEMENT(child), END_ELEMENT(root), END_DOCUMENT
        assertEquals("There should be exactly 6 SAX events", 6, events.size());

        // Verify the first and last event types
        assertEquals("First event should be START_DOCUMENT",
                SaxEvent.START_DOCUMENT, events.get(0).getType());
        assertEquals("Last event should be END_DOCUMENT",
                SaxEvent.END_DOCUMENT, events.get(events.size() - 1).getType());

        // Verify element names for start/end element events
        assertEquals("Root element name", "root", events.get(1).getElementName());
        assertEquals("Child element name", "child", events.get(2).getElementName());
        assertEquals("Child end element name", "child", events.get(3).getElementName());
        assertEquals("Root end element name", "root", events.get(4).getElementName());
    }
}
