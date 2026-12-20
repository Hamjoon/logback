package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_11_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder with a dummy ContextAware
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // ContextAwareImpl requires a Context and an owner object
        ContextAwareImpl ca = new ContextAwareImpl(mockContext, this);
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        // sanity check – the internal event list must be empty at start
        List<?> events = recorder.getSaxEventList();
        assertTrue("event list should be empty before any call", events.isEmpty());

        // -----------------------------------------------------------------
        // Act – push an element onto the element path via startElement
        // -----------------------------------------------------------------
        Attributes attrs = Mockito.mock(Attributes.class);
        recorder.startElement("", "parent", "parent", attrs);

        // obtain the private ElementPath field via reflection
        Field pathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        pathField.setAccessible(true);
        ElementPath path = (ElementPath) pathField.get(recorder);
        assertEquals("element path should contain one element after startElement", 1, path.size());

        // -----------------------------------------------------------------
        // Act – call endElement, which should add an EndEvent and pop the path
        // -----------------------------------------------------------------
        recorder.endElement("", "parent", "parent");

        // -----------------------------------------------------------------
        // Assert – the element path must be empty again
        // -----------------------------------------------------------------
        assertEquals("element path should be empty after matching endElement", 0, path.size());

        // -----------------------------------------------------------------
        // Assert – exactly one event must have been recorded and it must be an EndEvent
        // -----------------------------------------------------------------
        assertEquals("exactly one event should have been recorded", 1, events.size());
        Object endEvent = events.get(0);
        assertTrue("Recorded event should be an EndEvent",
                endEvent.getClass().getSimpleName().endsWith("EndEvent"));

        // -----------------------------------------------------------------
        // Assert – the EndEvent must contain the same arguments that were passed to endElement
        // -----------------------------------------------------------------
        // The EndEvent class (inner class of SaxEventRecorder) stores the three strings
        // as private fields named namespaceURI, localName and qName.
        Field nsField = endEvent.getClass().getDeclaredField("namespaceURI");
        Field localField = endEvent.getClass().getDeclaredField("localName");
        Field qNameField = endEvent.getClass().getDeclaredField("qName");
        nsField.setAccessible(true);
        localField.setAccessible(true);
        qNameField.setAccessible(true);

        assertEquals("namespaceURI must match", "", nsField.get(endEvent));
        assertEquals("localName must match", "parent", localField.get(endEvent));
        assertEquals("qName must match", "parent", qNameField.get(endEvent));
    }
}
