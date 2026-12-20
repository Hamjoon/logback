package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // case 1: a non‑null namespace URI should be returned unchanged
        String ns = "http://example.com/ns";
        SaxEvent eventWithNs = new SaxEvent(
                /* namespaceURI */ ns,
                /* localName */ "local",
                /* qName */ "qName",
                /* locator */ (Locator) null);
        assertEquals("The namespace URI should be returned as supplied", ns, eventWithNs.getNamespaceURI());

        // case 2: a null namespace URI should be reported as null
        SaxEvent eventWithNullNs = new SaxEvent(
                /* namespaceURI */ null,
                /* localName */ "local",
                /* qName */ "qName",
                /* locator */ (Locator) null);
        assertNull("The namespace URI should be null when constructed with null", eventWithNullNs.getNamespaceURI());
    }
}
