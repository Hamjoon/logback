package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQName() {
        // Create a SaxEvent instance and set a qualified name
        SaxEvent event = new SaxEvent();
        String expectedQName = "myTestElement";
        event.setQName(expectedQName);

        // Verify that getQName returns the value that was set
        assertEquals("The QName should match the value set via setQName()", expectedQName, event.getQName());

        // Verify the default state (when no QName has been set) returns null
        SaxEvent defaultEvent = new SaxEvent();
        assertNull("A newly created SaxEvent should have a null QName", defaultEvent.getQName());
    }
}
