package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_10_SBTest {

    @Test
    public void testGetLastEvent() {
        // 1. Create a recorder with the minimal required constructor arguments
        ContextBase context = new ContextBase();
        // the ElementPath argument is optional for the constructor we use
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // 2. When no events have been recorded, getLastEvent() must return null
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // 3. Record a start‑element event and verify that it becomes the last event
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        recorder.recordStartElement("firstElement", (Attributes) attrs);

        SaxEvent last = recorder.getLastEvent();
        assertNotNull("Expected a non‑null event after recording one", last);
        assertEquals("Event type should be START_ELEMENT",
                SaxEvent.EventType.START_ELEMENT, last.getEventType());
        assertEquals("Event name should match the recorded element",
                "firstElement", last.getName());

        // 4. Record a second start‑element event and verify that getLastEvent() now returns the new one
        recorder.recordStartElement("secondElement", new AttributesImpl());

        SaxEvent lastAfterSecond = recorder.getLastEvent();
        assertNotNull("Expected a non‑null event after recording a second element", lastAfterSecond);
        assertEquals("Event type should still be START_ELEMENT",
                SaxEvent.EventType.START_ELEMENT, lastAfterSecond.getEventType());
        assertEquals("Event name should be the second recorded element",
                "secondElement", lastAfterSecond.getName());
    }
}
