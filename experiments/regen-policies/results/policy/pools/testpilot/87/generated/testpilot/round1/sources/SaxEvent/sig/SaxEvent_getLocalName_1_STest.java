package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Attributes;

/**
 * Test class for {@link SaxEvent#getLocalName()}.
 */
public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // Arrange: create a SaxEvent with a known local name.
        String expectedLocalName = "myTestElement";
        // The constructor signature used here matches the Logback implementation:
        // SaxEvent(int type, String name, String namespaceURI, String qName, Attributes attributes)
        SaxEvent event = new SaxEvent(0, expectedLocalName, null, null, (Attributes) null);

        // Act: retrieve the local name.
        String actualLocalName = event.getLocalName();

        // Assert: the returned name must be exactly the one supplied at construction.
        assertEquals("The local name returned by getLocalName() should match the constructor argument",
                     expectedLocalName, actualLocalName);
    }
}
