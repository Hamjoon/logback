package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // Mock an Attributes instance – SaxEvent does not use it for getLocalName()
        Attributes attrs = Mockito.mock(Attributes.class);

        // The original test used SaxEvent.START_ELEMENT, but that constant is not
        // visible in the version of SaxEvent available in the test environment.
        // The actual value of the constant is not important for the behaviour
        // under test, so we use a literal that represents a start‑element event.
        int startElementType = 1; // equivalent to SaxEvent.START_ELEMENT

        // Create a SaxEvent with a non‑null local name
        SaxEvent eventWithLocal = new SaxEvent(
                startElementType,          // event type
                "element",                 // name
                "http://example.com",      // namespace URI
                "localElement",            // local name
                attrs,                     // attributes
                null);                     // body

        // Verify that getLocalName() returns the value supplied to the constructor
        assertEquals("localElement", eventWithLocal.getLocalName());

        // Create a SaxEvent with a null local name
        SaxEvent eventWithNullLocal = new SaxEvent(
                startElementType,
                "element",
                null,
                null,
                attrs,
                null);

        // Verify that getLocalName() correctly returns null
        assertNull(eventWithNullLocal.getLocalName());
    }
}
