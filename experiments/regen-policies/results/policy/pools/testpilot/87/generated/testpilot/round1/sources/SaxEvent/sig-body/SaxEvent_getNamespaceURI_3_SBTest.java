package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

public class SaxEvent_getNamespaceURI_3_SBTest {

    @Test
    public void testGetNamespaceURI() {
        // Prepare a simple (empty) attribute set
        Attributes attrs = new AttributesImpl();

        // Case 1: non‑null namespace URI
        String expectedNamespace = "http://example.com/ns";
        SaxEvent eventWithNs = new SaxEvent("testElement", attrs, expectedNamespace);
        assertEquals("The namespace URI should be returned unchanged",
                     expectedNamespace, eventWithNs.getNamespaceURI());

        // Case 2: null namespace URI
        SaxEvent eventWithNullNs = new SaxEvent("testElement", attrs, null);
        assertNull("A null namespace URI should be returned as null",
                   eventWithNullNs.getNamespaceURI());
    }
}
