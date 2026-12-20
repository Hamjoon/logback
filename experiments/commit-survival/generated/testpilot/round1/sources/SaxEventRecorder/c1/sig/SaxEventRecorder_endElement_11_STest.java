package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link SaxEventRecorder#endElement(String, String, String)}.
 */
public class SaxEventRecorder_endElement_11_STest {

    @Test
    public void testEndElement() {
        // Arrange – create a recorder and start an element so that endElement has a matching start.
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.startElement("", "testElement", "testElement");

        // Act – invoke the method under test.
        recorder.endElement("", "testElement", "testElement");

        // Assert – verify that two events have been recorded: a StartEvent followed by an EndEvent.
        java.util.List<SaxEvent> events = recorder.getEventList();
        assertEquals("Exactly two events should be recorded", 2, events.size());

        assertTrue("First event must be a StartEvent", events.get(0) instanceof StartEvent);
        assertTrue("Second event must be an EndEvent", events.get(1) instanceof EndEvent);

        EndEvent endEvent = (EndEvent) events.get(1);
        ElementPath path = endEvent.getElementPath();

        assertNotNull("ElementPath of the EndEvent must not be null", path);
        // The path should contain the element name we started with.
        assertThat("ElementPath should contain the element name 'testElement'",
                path.toString(), Matchers.containsString("testElement"));
    }
}
