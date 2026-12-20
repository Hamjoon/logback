package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Test class for {@link SaxEvent#getQName()}.
 */
public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQName() {
        // Arrange: create a SaxEvent with a known qualified name.
        String expectedQName = "ns:element";
        String localName = "element";
        String namespaceURI = "http://example.com/ns";
        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        SaxEvent event = new SaxEvent(expectedQName, localName, namespaceURI, attrs);

        // Act: retrieve the qualified name.
        String actualQName = event.getQName();

        // Assert: the returned qualified name matches the one supplied at construction.
        assertEquals("The qualified name returned by getQName() should match the constructor argument",
                     expectedQName, actualQName);
    }
}
