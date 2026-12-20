package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Test class for {@link SaxEvent#getLocalName()}.
 */
public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // Arrange: create a SaxEvent with a known local name.
        String expectedLocalName = "myTestElement";

        // The constructor signature for SaxEvent (as provided by Logback) is:
        // SaxEvent(String name, String namespaceURI, String qName, Locator locator)
        // We pass the expected local name and null for the other parameters.
        SaxEvent event = new SaxEvent(expectedLocalName, null, null, (Locator) null);

        // Act: retrieve the local name.
        String actualLocalName = event.getLocalName();

        // Assert: the returned name must be exactly the one supplied at construction.
        assertEquals(
                "The local name returned by getLocalName() should match the constructor argument",
                expectedLocalName,
                actualLocalName);
    }
}
