package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;

/**
 * Test that {@link SaxEvent#getNamespaceURI()} returns the namespace URI that was
 * supplied to the constructor.
 */
public class SaxEvent_getNamespaceURI_3_SBTest {

    @Test
    public void testGetNamespaceURI() {
        // Arrange: create a SaxEvent with a known namespace URI
        String expectedNamespace = "http://example.com/ns";
        AttributesImpl attributes = new AttributesImpl(); // empty attributes

        // SaxEvent constructor signature: SaxEvent(String elementName,
        //                                          String namespaceURI,
        //                                          String qName,
        //                                          Locator locator)
        SaxEvent event = new SaxEvent("testElement", expectedNamespace, "testElement", (Locator) null);

        // Act: retrieve the namespace URI from the event
        String actualNamespace = event.getNamespaceURI();

        // Assert: the returned namespace URI matches the one supplied at construction
        assertEquals("The namespace URI should be returned unchanged", expectedNamespace, actualNamespace);
    }
}
