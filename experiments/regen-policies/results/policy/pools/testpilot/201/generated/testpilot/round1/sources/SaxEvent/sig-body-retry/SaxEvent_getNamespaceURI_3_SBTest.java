package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Tests for {@link SaxEvent#getNamespaceURI()}.
 */
public class SaxEvent_getNamespaceURI_3_SBTest {

    @Test
    public void testGetNamespaceURI() {
        // ----- non‑null namespace URI -----
        String ns = "http://example.com/ns";

        // Minimal Locator implementation – all methods return default values.
        Locator dummyLocator = new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return -1; }
            @Override public int getColumnNumber() { return -1; }
        };

        SaxEvent eventWithNs = new SaxEvent(
                ns,          // namespaceURI
                "localName", // localName
                "qName",     // qName
                dummyLocator // locator (required by constructor)
        );
        assertEquals("The namespace URI should be returned unchanged.", ns, eventWithNs.getNamespaceURI());

        // ----- null namespace URI -----
        SaxEvent eventWithNullNs = new SaxEvent(
                null,        // namespaceURI
                "localName",
                "qName",
                dummyLocator
        );
        assertNull("When the namespace URI is null, getNamespaceURI() should return null.", eventWithNullNs.getNamespaceURI());
    }
}
