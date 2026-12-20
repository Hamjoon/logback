package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.AttributesImpl;

public class SaxEvent_getNamespaceURI_3_SBTest {

    @Test
    public void testGetNamespaceURI() {
        // Arrange: create a SaxEvent with a known namespace URI
        String expectedNamespace = "http://example.com/ns";
        AttributesImpl attributes = new AttributesImpl(); // empty attributes
        SaxEvent event = new SaxEvent("testElement", expectedNamespace, attributes);

        // Act: retrieve the namespace URI from the event
        String actualNamespace = event.getNamespaceURI();

        // Assert: the returned namespace URI matches the one supplied at construction
        assertEquals("The namespace URI should be returned unchanged", expectedNamespace, actualNamespace);
    }
}
