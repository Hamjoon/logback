package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // Verify that a non‑null value passed to the constructor is returned unchanged.
        String expected = "sample body text";
        BodyEvent event = new BodyEvent(expected, null);
        assertEquals("The text returned should match the one supplied to the constructor",
                     expected, event.getText());

        // Verify that a null value is handled correctly.
        BodyEvent nullEvent = new BodyEvent(null, null);
        assertNull("When constructed with null, getText should return null",
                   nullEvent.getText());
    }
}
