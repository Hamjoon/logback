package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertSame;

/**
 * Unit test for {@link SaxEventInterpreter#startElement(StartEvent)}.
 */
public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() {
        // Arrange: create a concrete Context, RuleStore, ElementPath and the interpreter under test
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new DefaultRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // Create a simple attribute set for the start element
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        // Build the StartEvent that will be fed to the interpreter
        ElementPath startEventPath = new ElementPath(); // path before the element is processed
        StartEvent startEvent = new StartEvent(startEventPath,
                                               "testElement",   // element name
                                               "",              // namespace URI
                                               "testElement",   // qName
                                               attrs,
                                               null);           // Locator (not needed for this test)

        // Act: invoke the method under test
        interpreter.startElement(startEvent);

        // Assert: the interpreter should have recorded exactly one event,
        // and that event must be the same instance we passed in.
        List<SaxEvent> events = interpreter.getEventList();
        assertThat(events, hasSize(1));
        assertSame(startEvent, events.get(0));
    }
}
