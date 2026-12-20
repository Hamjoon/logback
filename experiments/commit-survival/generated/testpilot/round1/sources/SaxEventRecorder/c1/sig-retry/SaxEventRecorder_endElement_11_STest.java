package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link SaxEventRecorder#endElement(String, String, String)}.
 *
 * The original test failed because the {@code SaxEventRecorder} API requires a {@link Context}
 * in its constructor and the {@code startElement} method also requires an {@link Attributes}
 * argument.  Moreover, the methods used to retrieve the recorded events and the element path
 * are not part of the public API in the version under test.  To keep the test independent of
 * those internal details we obtain the needed data via reflection.
 */
public class SaxEventRecorder_endElement_11_STest {

    @Test
    public void testEndElement() throws Exception {
        // Arrange – create a recorder with a dummy Context and start an element so that
        // endElement has a matching start.
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        Attributes emptyAttrs = new AttributesImpl(); // no attributes needed for this test
        recorder.startElement("", "testElement", "testElement", emptyAttrs);

        // Act – invoke the method under test.
        recorder.endElement("", "testElement", "testElement");

        // ----------------------------------------------------------------------
        // Retrieve the internal list of recorded events via reflection.
        // ----------------------------------------------------------------------
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventListField.get(recorder);

        // Assert – verify that two events have been recorded: a StartEvent followed by an EndEvent.
        assertEquals("Exactly two events should be recorded", 2, events.size());

        assertTrue("First event must be a StartEvent", events.get(0) instanceof StartEvent);
        assertTrue("Second event must be an EndEvent", events.get(1) instanceof EndEvent);

        // ----------------------------------------------------------------------
        // Retrieve the ElementPath from the EndEvent via reflection (the getter is not
        // part of the public API in this version).
        // ----------------------------------------------------------------------
        EndEvent endEvent = (EndEvent) events.get(1);
        Field elementPathField = EndEvent.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath path = (ElementPath) elementPathField.get(endEvent);

        assertNotNull("ElementPath of the EndEvent must not be null", path);
        // The path should contain the element name we started with.
        assertThat("ElementPath should contain the element name 'testElement'",
                path.toString(), Matchers.containsString("testElement"));
    }
}
