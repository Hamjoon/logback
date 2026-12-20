package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Test for {@link SaxEvent#getNamespaceURI()}.
 */
public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // Arrange: create a SaxEvent with a known namespace URI.
        // The actual event type value is not relevant for this test,
        // so we use a simple placeholder (e.g., 0).
        String expectedNamespace = "http://example.com/ns";
        SaxEvent event = new SaxEvent(
                0,                     // event type placeholder
                "testElement",        // element name
                expectedNamespace,    // namespace URI
                new AttributesImpl(),// empty attributes
                null                  // body/content
        );

        // Act: retrieve the namespace URI from the event.
        String actualNamespace = event.getNamespaceURI();

        // Assert: the returned namespace URI matches the one supplied at construction.
        assertEquals("The namespace URI should be returned unchanged",
                     expectedNamespace, actualNamespace);
    }
}
