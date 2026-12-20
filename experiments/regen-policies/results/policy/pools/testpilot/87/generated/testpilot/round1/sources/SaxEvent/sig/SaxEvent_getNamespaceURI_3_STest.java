package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // case 1: a non‑null namespace URI should be returned unchanged
        String ns = "http://example.com/ns";
        SaxEvent eventWithNs = new SaxEvent(
                /* type */ 0,
                ns,
                /* localName */ "local",
                /* qName */ "qName",
                /* attributes */ (Attributes) null);
        assertEquals("The namespace URI should be returned as supplied", ns, eventWithNs.getNamespaceURI());

        // case 2: a null namespace URI should be reported as null
        SaxEvent eventWithNullNs = new SaxEvent(
                /* type */ 0,
                /* namespaceURI */ null,
                /* localName */ "local",
                /* qName */ "qName",
                /* attributes */ (Attributes) null);
        assertNull("The namespace URI should be null when constructed with null", eventWithNullNs.getNamespaceURI());
    }
}
