package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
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

        // Use a concrete configurator (JoranConfigurator) instead of the abstract GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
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

        // Verify the first and last events are document boundaries (we only check their class types)
        assertTrue("First event should be a document start event",
                events.get(0) instanceof ch.qos.logback.core.joran.event.StartEvent);
        assertTrue("Last event should be a document end event",
                events.get(events.size() - 1) instanceof ch.qos.logback.core.joran.event.EndEvent);

        // Verify element names for start/end element events using the concrete event classes
        assertTrue(events.get(1) instanceof StartEvent);
        assertEquals("Root element name", "root", ((StartEvent) events.get(1)).getElementName());

        assertTrue(events.get(2) instanceof StartEvent);
        assertEquals("Child element name", "child", ((StartEvent) events.get(2)).getElementName());

        assertTrue(events.get(3) instanceof EndEvent);
        assertEquals("Child end element name", "child", ((EndEvent) events.get(3)).getElementName());

        assertTrue(events.get(4) instanceof EndEvent);
        assertEquals("Root end element name", "root", ((EndEvent) events.get(4)).getElementName());
    }
}
