package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() {
        // Arrange: create interpreter and a mock context
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Context mockContext = Mockito.mock(Context.class);
        interpreter.setContext(mockContext);

        // Create a StartEvent with a simple element name and one attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        StartEvent startEvent = new StartEvent("myElement", attrs);

        // Act: invoke the method under test
        interpreter.startElement(startEvent);

        // Assert: the interpreter should have recorded the event
        List<SaxEvent> events = interpreter.getEventList();
        assertNotNull("Event list must not be null", events);
        assertEquals("Exactly one event should have been recorded", 1, events.size());
        assertSame("The recorded event must be the same instance passed to startElement",
                startEvent, events.get(0));
    }
}
