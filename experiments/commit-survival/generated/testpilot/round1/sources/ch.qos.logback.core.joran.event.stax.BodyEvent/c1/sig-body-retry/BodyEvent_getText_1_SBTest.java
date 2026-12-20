package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // Normal, non‑null text
        String expected = "Hello World";
        Location loc = new Location("testFile.xml", 1, 1);
        BodyEvent event = new BodyEvent(expected, loc);
        assertEquals(
                "The text returned by getText() should match the constructor argument",
                expected,
                event.getText()
        );

        // Null text handling
        BodyEvent nullEvent = new BodyEvent(null, loc);
        assertNull(
                "getText() should return null when the BodyEvent was constructed with null",
                nullEvent.getText()
        );
    }
}
