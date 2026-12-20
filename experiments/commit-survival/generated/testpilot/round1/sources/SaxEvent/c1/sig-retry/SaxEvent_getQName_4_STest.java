package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.LocatorImpl;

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
        LocatorImpl locator = new LocatorImpl(); // simple locator (can be empty)

        SaxEvent event = new SaxEvent(expectedQName, localName, namespaceURI, locator);

        // Act: retrieve the qualified name.
        String actualQName = event.getQName();

        // Assert: the returned qualified name matches the one supplied at construction.
        assertEquals(
                "The qualified name returned by getQName() should match the constructor argument",
                expectedQName,
                actualQName);
    }
}
