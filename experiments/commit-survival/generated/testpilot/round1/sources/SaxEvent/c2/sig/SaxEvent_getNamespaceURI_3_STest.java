package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // Test with a non‑null namespace URI
        String ns = "http://example.com/ns";
        StartEvent eventWithNs = new StartEvent("element", ns, null);
        assertEquals("Namespace URI should be returned as set", ns, eventWithNs.getNamespaceURI());

        // Test with a null namespace URI
        StartEvent eventWithoutNs = new StartEvent("element", null, null);
        assertNull("Namespace URI should be null when not set", eventWithoutNs.getNamespaceURI());
    }
}
