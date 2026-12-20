package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_11_STest {

    @Test
    public void testEndElement() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a recorder with a minimal Context
        // ------------------------------------------------------------
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // ------------------------------------------------------------
        // Act – record a start‑element followed by an end‑element
        // ------------------------------------------------------------
        // start <parent>
        recorder.startElement("", "parent", "parent", new AttributesImpl());

        // sanity check: the element path should now contain one element
        Field pathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        pathField.setAccessible(true);
        ElementPath pathAfterStart = (ElementPath) pathField.get(recorder);
        assertEquals("ElementPath should contain one element after startElement", 1, pathAfterStart.size());

        // end </parent>
        recorder.endElement("", "parent", "parent");

        // ------------------------------------------------------------
        // Assert – verify that an EndEvent was recorded correctly
        // ------------------------------------------------------------
        Field listField = SaxEventRecorder.class.getDeclaredField("eventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEventRecorder.SaxEvent> events = (List<SaxEventRecorder.SaxEvent>) listField.get(recorder);

        // we expect exactly two events: one start and one end
        assertEquals("Two events (start + end) should be recorded", 2, events.size());

        // the second event must be an EndEvent (inner class of SaxEventRecorder)
        SaxEventRecorder.SaxEvent endEvent = events.get(1);
        assertTrue("Second event should be an EndEvent",
                endEvent.getClass().getSimpleName().endsWith("EndEvent"));

        // The EndEvent should expose the element name; use reflection to read the private field 'name'
        Field nameField = endEvent.getClass().getDeclaredField("name");
        nameField.setAccessible(true);
        String recordedName = (String) nameField.get(endEvent);
        assertEquals("The recorded end‑element name must match the qName used", "parent", recordedName);

        // ------------------------------------------------------------
        // Assert – the element path must be back to empty after the end element
        // ------------------------------------------------------------
        ElementPath pathAfterEnd = (ElementPath) pathField.get(recorder);
        assertEquals("ElementPath should be empty after matching endElement", 0, pathAfterEnd.size());
    }
}
