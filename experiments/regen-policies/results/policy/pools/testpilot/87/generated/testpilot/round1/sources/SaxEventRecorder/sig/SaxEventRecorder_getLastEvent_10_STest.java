package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEvent.Type;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_10_STest {

    @Test
    public void testGetLastEvent() {
        // ------------------------------------------------------------
        // Arrange – create a recorder with a dummy ContextAware implementation
        // ------------------------------------------------------------
        Context context = new ContextBase();
        ContextAwareImpl contextAware = new ContextAwareImpl(context, "recorder");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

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
        assertEquals("The type of the last event should be START_ELEMENT",
                Type.START_ELEMENT, last.getType());
        assertEquals("parent", last.getElementPath().getElementName());

        // ------------------------------------------------------------
        // Record a nested start element "child"
        // ------------------------------------------------------------
        recorder.startElement("", "child", "child", emptyAttrs);
        last = recorder.getLastEvent();
        assertNotNull(last);
        assertEquals(Type.START_ELEMENT, last.getType());
        assertEquals("child", last.getElementPath().getElementName());

        // ------------------------------------------------------------
        // Record the end of "child"
        // ------------------------------------------------------------
        recorder.endElement("", "child", "child");
        last = recorder.getLastEvent();
        assertNotNull(last);
        assertEquals(Type.END_ELEMENT, last.getType());
        assertEquals("child", last.getElementPath().getElementName());

        // ------------------------------------------------------------
        // Record the end of "parent"
        // ------------------------------------------------------------
        recorder.endElement("", "parent", "parent");
        last = recorder.getLastEvent();
        assertNotNull(last);
        assertEquals(Type.END_ELEMENT, last.getType());
        assertEquals("parent", last.getElementPath().getElementName());
    }
}
