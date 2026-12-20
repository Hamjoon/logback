package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // Normal case: a non‑null namespace URI
        String ns = "http://example.com/ns";
        // Use the numeric value for the START event (0) as the START constant is not exposed.
        SaxEvent event = new SaxEvent(0, "testElement", ns, null);
        assertEquals("Namespace URI should be returned as set", ns, event.getNamespaceURI());

        // Edge case: a null namespace URI
        SaxEvent eventNull = new SaxEvent(0, "testElement", null, null);
        assertNull("Namespace URI should be null when not set", eventNull.getNamespaceURI());
    }
}
