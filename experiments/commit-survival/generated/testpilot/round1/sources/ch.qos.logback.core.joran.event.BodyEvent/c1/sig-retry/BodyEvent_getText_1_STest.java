package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // regular non‑null text
        String sample = "sample body text";
        BodyEvent event = new BodyEvent(sample, (Locator) null);
        assertEquals("The text returned should match the one supplied to the constructor",
                sample, event.getText());

        // null text – BodyEvent should be able to represent a null body
        BodyEvent nullEvent = new BodyEvent(null, (Locator) null);
        assertNull("The text should be null when the event is constructed with a null argument",
                nullEvent.getText());

        // empty string – should be returned unchanged
        BodyEvent emptyEvent = new BodyEvent("", (Locator) null);
        assertEquals("Empty string should be returned unchanged", "", emptyEvent.getText());
    }
}
