package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_10_STest {

    @Test
    public void testGetLastEvent() {
        // ------------------------------------------------------------
        // Arrange – create a recorder with a Context
        // ------------------------------------------------------------
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // ------------------------------------------------------------
        // Act & Assert – before any events the last event must be null
        // ------------------------------------------------------------
        assertNull("Last event should be null before any events are recorded",
                recorder.getLastEvent());

        // ------------------------------------------------------------
        // Record a start element "parent"
        // ------------------------------------------------------------
        AttributesImpl emptyAttrs = new AttributesImpl();
        recorder.startElement("", "parent", "parent", emptyAttrs);

        SaxEvent last = recorder.getLastEvent();
        assertNotNull("Last event must not be null after a start element", last);
        assertTrue("The last event should represent a start element",
                last.toString().contains("START_ELEMENT"));
        assertTrue("The element name should be 'parent'",
                last.toString().contains("parent"));

        // ------------------------------------------------------------
        // Record a nested start element "child"
        // ------------------------------------------------------------
        recorder.startElement("", "child", "child", emptyAttrs);
        last = recorder.getLastEvent();
        assertNotNull(last);
        assertTrue(last.toString().contains("START_ELEMENT"));
        assertTrue(last.toString().contains("child"));

        // ------------------------------------------------------------
        // Record the end of "child"
        // ------------------------------------------------------------
        recorder.endElement("", "child", "child");
        last = recorder.getLastEvent();
        assertNotNull(last);
        assertTrue(last.toString().contains("END_ELEMENT"));
        assertTrue(last.toString().contains("child"));

        // ------------------------------------------------------------
        // Record the end of "parent"
        // ------------------------------------------------------------
        recorder.endElement("", "parent", "parent");
        last = recorder.getLastEvent();
        assertNotNull(last);
        assertTrue(last.toString().contains("END_ELEMENT"));
        assertTrue(last.toString().contains("parent"));
    }
}
