package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_11_STest {

    @Test
    public void testEndElement() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a recorder with a minimal ContextAware instance
        // ------------------------------------------------------------
        Context context = new ContextBase();
        ContextAwareImpl contextAware = new ContextAwareImpl(context);
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // ------------------------------------------------------------
        // Act – record a start‑element followed by an end‑element
        // ------------------------------------------------------------
        // start <parent>
        recorder.startElement("", "parent", "parent", new AttributesImpl());

        // sanity check: the element path should now contain one element
        ElementPath pathAfterStart = recorder.getElementPath();
        assertEquals("ElementPath should contain one element after startElement", 1, pathAfterStart.size());

        // end </parent>
        recorder.endElement("", "parent", "parent");

        // ------------------------------------------------------------
        // Assert – verify that an EndEvent was recorded correctly
        // ------------------------------------------------------------
        List<SaxEventRecorder.SaxEvent> events = recorder.getEventList();
        // we expect exactly two events: one start and one end
        assertEquals("Two events (start + end) should be recorded", 2, events.size());

        // the second event must be an EndEvent (inner class of SaxEventRecorder)
        SaxEventRecorder.SaxEvent endEvent = events.get(1);
        // The concrete class name should be SaxEventRecorder$EndEvent
        assertTrue("Second event should be an EndEvent",
                endEvent.getClass().getSimpleName().endsWith("EndEvent"));

        // The EndEvent should expose the element name; use reflection to read the private field 'name'
        // (the field exists in the actual Logback implementation)
        java.lang.reflect.Field nameField = endEvent.getClass().getDeclaredField("name");
        nameField.setAccessible(true);
        String recordedName = (String) nameField.get(endEvent);
        assertEquals("The recorded end‑element name must match the qName used", "parent", recordedName);

        // ------------------------------------------------------------
        // Assert – the element path must be back to empty after the end element
        // ------------------------------------------------------------
        ElementPath pathAfterEnd = recorder.getElementPath();
        assertEquals("ElementPath should be empty after matching endElement", 0, pathAfterEnd.size());
    }
}
