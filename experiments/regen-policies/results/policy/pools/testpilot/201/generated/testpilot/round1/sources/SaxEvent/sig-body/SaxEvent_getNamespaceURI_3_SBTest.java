package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Tests for {@link SaxEvent#getNamespaceURI()}.
 */
public class SaxEvent_getNamespaceURI_3_SBTest {

    @Test
    public void testGetNamespaceURI() {
        // ----- non‑null namespace URI -----
        String ns = "http://example.com/ns";
        SaxEvent eventWithNs = new SaxEvent(
                ns,                     // namespaceURI
                "localName",           // localName
                "qName",                // qName
                new AttributesImpl(), // attributes (empty)
                0                      // type (value not relevant for this test)
        );
        assertEquals("The namespace URI should be returned unchanged.", ns, eventWithNs.getNamespaceURI());

        // ----- null namespace URI -----
        SaxEvent eventWithNullNs = new SaxEvent(
                null,                  // namespaceURI
                "localName",
                "qName",
                new AttributesImpl(),
                0
        );
        assertNull("When the namespace URI is null, getNamespaceURI() should return null.", eventWithNullNs.getNamespaceURI());
    }
}
