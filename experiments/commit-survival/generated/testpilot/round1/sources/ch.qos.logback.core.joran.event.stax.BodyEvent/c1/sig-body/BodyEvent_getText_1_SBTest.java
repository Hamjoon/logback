package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // Normal, non‑null text
        String expected = "Hello World";
        BodyEvent event = new BodyEvent(expected);
        assertEquals("The text returned by getText() should match the constructor argument", 
                     expected, event.getText());

        // Null text handling
        BodyEvent nullEvent = new BodyEvent(null);
        assertNull("getText() should return null when the BodyEvent was constructed with null", 
                   nullEvent.getText());
    }
}
