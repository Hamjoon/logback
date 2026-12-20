package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setDocumentLocator_9_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);
        // Create a minimal ContextAwareImpl instance required by SaxEventInterpreter
        Context context = new ContextBase();
        ContextAwareImpl ca = new ContextAwareImpl(context) {};
        // Instantiate the interpreter
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ca);

        // Act: set the document locator and fire a few SAX events
        interpreter.setDocumentLocator(mockLocator);

        // Simulate a start element
        Attributes attrs = new AttributesImpl(); // empty attributes
        interpreter.startElement("", "testElement", "testElement", attrs);

        // Simulate character data (body)
        char[] chars = "abc".toCharArray();
        interpreter.characters(chars, 0, chars.length);

        // Simulate an end element
        interpreter.endElement("", "testElement", "testElement");

        // Retrieve the generated events
        List<SaxEvent> events = interpreter.getEventList();

        // Assert: we should have exactly three events: Start, Body, End
        assertEquals("Expected three events (Start, Body, End)", 3, events.size());

        // Verify that each event carries the same Locator that was set
        for (SaxEvent event : events) {
            assertSame("Event should retain the Locator set via setDocumentLocator",
                    mockLocator, event.getLocator());
        }

        // Additionally, verify the concrete types of the events for sanity
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);
    }
}
