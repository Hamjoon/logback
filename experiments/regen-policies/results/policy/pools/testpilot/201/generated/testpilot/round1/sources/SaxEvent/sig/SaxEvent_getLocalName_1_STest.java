package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // Verify that a value set via setLocalName() is returned correctly.
        SaxEvent event = new SaxEvent();
        String expected = "myLocalName";
        event.setLocalName(expected);
        assertEquals("The local name should be returned as set", expected, event.getLocalName());

        // Verify the default state (no value set) returns null.
        SaxEvent defaultEvent = new SaxEvent();
        assertNull("Local name should be null when not set", defaultEvent.getLocalName());
    }
}
