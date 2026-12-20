package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // Normal case: a non‑null namespace URI
        String ns = "http://example.com/ns";
        SaxEvent event = new SaxEvent(SaxEvent.START, "testElement", ns, null);
        assertEquals("Namespace URI should be returned as set", ns, event.getNamespaceURI());

        // Edge case: a null namespace URI
        SaxEvent eventNull = new SaxEvent(SaxEvent.START, "testElement", null, null);
        assertNull("Namespace URI should be null when not set", eventNull.getNamespaceURI());
    }
}
