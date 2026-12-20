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

        // Create a SaxEvent with a non‑null local name
        SaxEvent eventWithLocal = new SaxEvent(
                SaxEvent.START_ELEMENT,   // event type
                "element",                // name
                "http://example.com",     // namespace URI
                "localElement",           // local name
                attrs,                    // attributes
                null);                    // body

        // Verify that getLocalName() returns the value supplied to the constructor
        assertEquals("localElement", eventWithLocal.getLocalName());

        // Create a SaxEvent with a null local name
        SaxEvent eventWithNullLocal = new SaxEvent(
                SaxEvent.START_ELEMENT,
                "element",
                null,
                null,
                attrs,
                null);

        // Verify that getLocalName() correctly returns null
        assertNull(eventWithNullLocal.getLocalName());
    }
}
