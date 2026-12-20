package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() {
        // Arrange: create the required collaborators for SaxEventInterpreter
        Context context = new ContextBase();                     // a real Context implementation
        RuleStore ruleStore = new SimpleRuleStore();            // default rule store
        ElementPath elementPath = new ElementPath();            // empty element path
        List<SaxEvent> recordedEvents = new ArrayList<>();      // list that will receive events

        // Build the interpreter with the constructor that matches the current API
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, elementPath, recordedEvents);

        // Create a StartEvent – the constructor now requires an ElementPath and a Locator
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        Locator locator = null; // no location information needed for this test
        StartEvent startEvent = new StartEvent(
                new ElementPath(),          // element path for the event itself
                "myElement",               // element name
                "",                         // namespace URI
                "myElement",                // qualified name
                attrs,                      // attributes
                locator);                  // locator (can be null)

        // Act: invoke the method under test
        interpreter.startElement(startEvent);

        // Assert: the interpreter should have recorded exactly the event we passed
        List<SaxEvent> events = interpreter.getEventList();
        assertNotNull("Event list must not be null", events);
        assertEquals("Exactly one event should have been recorded", 1, events.size());
        assertSame("The recorded event must be the same instance passed to startElement",
                startEvent, events.get(0));
    }
}
