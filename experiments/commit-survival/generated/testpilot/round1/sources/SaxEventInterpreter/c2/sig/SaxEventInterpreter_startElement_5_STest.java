package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import java.util.List;
import static org.junit.Assert.assertSame;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link SaxEventInterpreter#startElement(StartEvent)}.
 */
public class SaxEventInterpreter_startElement_5_STest {

    @Test
    public void testStartElement() {
        // Arrange: create a context and the interpreter under test
        Context context = new Context();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // Create a simple attribute set for the start element
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        // Build the StartEvent that will be fed to the interpreter
        StartEvent startEvent = new StartEvent("testElement", attrs, 10, 0);

        // Act: invoke the method under test
        interpreter.startElement(startEvent);

        // Assert: the interpreter should have recorded exactly one event,
        // and that event must be the same instance we passed in.
        List<SaxEvent> events = interpreter.getEventList();
        assertThat(events, hasSize(1));
        assertSame(startEvent, events.get(0));
    }
}
