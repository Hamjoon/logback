package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SaxEvent_getQName_4_SBTest {

    @Test
    public void testGetQName() {
        // Normal case – non‑null qualified name
        SaxEvent event = new SaxEvent("myElement", (Attributes) null, null, 42);
        assertEquals("myElement", event.getQName());

        // Edge case – null qualified name should be returned as null
        SaxEvent nullEvent = new SaxEvent(null, (Attributes) null, null, 0);
        assertNull(nullEvent.getQName());
    }
}
