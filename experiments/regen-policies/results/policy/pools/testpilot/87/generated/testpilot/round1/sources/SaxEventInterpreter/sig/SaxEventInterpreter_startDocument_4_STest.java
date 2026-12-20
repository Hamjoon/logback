package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_STest {

    @Test
    public void testStartDocument() throws SAXException {
        // Arrange: create a ContextAwareImpl (required by SaxEventInterpreter) and the interpreter.
        Context context = new ContextBase();
        ContextAwareImpl contextAware = new ContextAwareImpl(context);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(contextAware);

        // Act 1: invoke startDocument on a fresh interpreter.
        interpreter.startDocument();

        // Assert 1: the internal event list should be empty.
        List<SaxEvent> eventsAfterFirstStart = interpreter.getEventList();
        assertNotNull("Event list must not be null", eventsAfterFirstStart);
        assertTrue("Event list should be empty after first startDocument()", eventsAfterFirstStart.isEmpty());

        // Act 2: add a dummy start element event to the interpreter.
        // We use a simple mock for Attributes because the interpreter does not inspect them for this test.
        Attributes mockAttrs = org.mockito.Mockito.mock(Attributes.class);
        interpreter.startElement("", "testElement", "testElement", mockAttrs);

        // Verify that an event was recorded.
        List<SaxEvent> eventsAfterElement = interpreter.getEventList();
        assertEquals("One event should have been recorded after startElement", 1, eventsAfterElement.size());
        assertTrue("Recorded event should be a StartEvent", eventsAfterElement.get(0) instanceof StartEvent);

        // Act 3: call startDocument again – it should clear the previously recorded events.
        interpreter.startDocument();

        // Assert 2: the event list must be cleared.
        List<SaxEvent> eventsAfterSecondStart = interpreter.getEventList();
        assertNotNull("Event list must not be null after second startDocument()", eventsAfterSecondStart);
        assertTrue("Event list should be empty after second startDocument()", eventsAfterSecondStart.isEmpty());
    }
}
