package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // Verify that a value supplied via the constructor is returned correctly.
        String expected = "myLocalName";
        // The SaxEvent constructor expects: (String name, String namespaceURI, String qName, Locator locator)
        SaxEvent event = new SaxEvent(expected, "http://example.org/ns", "qName", (Locator) null);
        assertEquals("The local name should be returned as set via the constructor",
                expected, event.getLocalName());

        // Verify that when the name argument is null the getter returns null.
        SaxEvent defaultEvent = new SaxEvent(null, "http://example.org/ns", "qName", (Locator) null);
        assertNull("Local name should be null when the constructor argument is null",
                defaultEvent.getLocalName());
    }
}
